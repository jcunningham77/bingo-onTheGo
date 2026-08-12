package com.otg.bingo.repository.internal

import com.otg.bingo.Secrets
import com.otg.bingo.util.loggi
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.time.Duration.Companion.seconds

// ---------------------------------------------------------------------------
// Phoenix channel protocol message shapes
// ---------------------------------------------------------------------------

@Serializable
private data class PhxMessage(
    val event: String,
    val topic: String,
    val payload: JsonObject,
    val ref: String? = null,
    @SerialName("join_ref") val joinRef: String? = null,
)

@Serializable
private data class PostgresChangesConfig(
    val event: String = "*",
    val schema: String = "public",
    val table: String,
)

@Serializable
private data class RealtimeConfig(
    @SerialName("postgres_changes") val postgresChanges: List<PostgresChangesConfig>,
)

@Serializable
private data class JoinPayload(
    val config: RealtimeConfig,
    @SerialName("access_token") val accessToken: String? = null,
)

private val realtimeJson =
    Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

// ---------------------------------------------------------------------------
// Client
// ---------------------------------------------------------------------------

/**
 * Thin wrapper around the Supabase Realtime WebSocket protocol (Phoenix channels).
 *
 * Usage:
 * ```kotlin
 * realtimeClient.tableChanges("Card", "CompletedTiles").collect { /* re-fetch */ }
 * ```
 *
 * The returned [Flow] automatically reconnects after any disconnection or error.
 * Cancel the collector's coroutine to stop subscribing.
 */
class SupabaseRealtimeClient(
    private val httpClient: HttpClient,
    private val tokenProvider: () -> String?,
    private val authCallbacks: AuthCallbackHolder = AuthCallbackHolder(),
) {
    private val wsUrl: String
        get() {
            val base = SUPABASE_HOST.replace("https://", "wss://").trimEnd('/')
            return "$base/realtime/v1/websocket?apikey=${Secrets.supabaseAnonKey}&vsn=1.0.0"
        }

    /**
     * Emits [Unit] each time a Postgres INSERT / UPDATE / DELETE event arrives
     * for any of the given [tables] in the `public` schema.
     * Reconnects automatically after disconnections, backing off exponentially
     * (5s, 10s, 20s... capped at [MAX_RECONNECT_DELAY]) so a persistently failing
     * handshake (e.g. a 400 from a bad request) doesn't hammer the server forever
     * at a fixed interval. The delay resets once a connection is established.
     */
    fun tableChanges(vararg tables: String): Flow<Unit> =
        channelFlow {
            var consecutiveFailures = 0
            while (true) {
                var jwtExpired = false
                try {
                    loggi("Realtime: connecting to $wsUrl")
                    val session = httpClient.webSocketSession(wsUrl)
                    consecutiveFailures = 0

                    // Join one channel per table
                    tables.forEachIndexed { index, table ->
                        val ref = "${index + 1}"
                        val joinPayload =
                            JoinPayload(
                                config =
                                    RealtimeConfig(
                                        postgresChanges = listOf(PostgresChangesConfig(table = table)),
                                    ),
                                accessToken = tokenProvider(),
                            )
                        val msg =
                            PhxMessage(
                                event = "phx_join",
                                topic = "realtime:public:$table",
                                payload =
                                    realtimeJson.parseToJsonElement(
                                        realtimeJson.encodeToString(joinPayload),
                                    ) as JsonObject,
                                ref = ref,
                                joinRef = ref,
                            )
                        session.send(Frame.Text(realtimeJson.encodeToString(msg)))
                        loggi("Realtime: joined channel for table=$table (ref=$ref)")
                    }

                    // Heartbeat loop — keeps the connection alive (server closes after ~60 s silence)
                    val heartbeatJob =
                        launch {
                            var hbRef = tables.size + 1
                            while (true) {
                                delay(25.seconds)
                                val hb =
                                    PhxMessage(
                                        event = "heartbeat",
                                        topic = "phoenix",
                                        payload = realtimeJson.parseToJsonElement("{}") as JsonObject,
                                        ref = "${hbRef++}",
                                    )
                                runCatching { session.send(Frame.Text(realtimeJson.encodeToString(hb))) }
                                    .onFailure { loggi("Realtime: heartbeat send failed: ${it.message}") }
                            }
                        }

                    try {
                        for (frame in session.incoming) {
                            val text = (frame as? Frame.Text)?.readText() ?: continue
                            loggi("Realtime: received frame: $text")

                            if (isInvalidJwtError(text)) {
                                loggi("Realtime: JWT expired — refreshing token")
                                val refreshed = authCallbacks.onRefreshToken?.invoke() ?: false
                                if (refreshed) {
                                    jwtExpired = true
                                    break // reconnect immediately with fresh token
                                } else {
                                    authCallbacks.onAuthFailure?.invoke()
                                    break
                                }
                            }

                            if (isPostgresChangeEvent(text)) {
                                loggi("Realtime: postgres_changes event — triggering leaderboard refresh")
                                send(Unit)
                            }
                        }
                        if (!jwtExpired) loggi("Realtime: incoming channel closed, reconnecting")
                    } finally {
                        heartbeatJob.cancel()
                        runCatching { session.close() }
                    }
                } catch (e: Exception) {
                    consecutiveFailures++
                    loggi("Realtime: connection error: ${e.message}, retrying (failure #$consecutiveFailures)")
                }

                if (!jwtExpired) {
                    val backoff = (RECONNECT_BASE_DELAY * (1 shl consecutiveFailures.coerceAtMost(5))).coerceAtMost(MAX_RECONNECT_DELAY)
                    delay(backoff)
                }
            }
        }

    private companion object {
        val RECONNECT_BASE_DELAY = 2.5.seconds
        val MAX_RECONNECT_DELAY = 60.seconds
    }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Returns true if the raw WebSocket frame JSON represents a Supabase Realtime
 * `postgres_changes` event.
 */
private fun isPostgresChangeEvent(json: String): Boolean =
    runCatching {
        realtimeJson
            .parseToJsonElement(json)
            .let { it as? JsonObject }
            ?.get("event")
            ?.jsonPrimitive
            ?.content == "postgres_changes"
    }.getOrDefault(false)

/**
 * Returns true if the frame is a Phoenix server reply indicating an expired JWT.
 * Realtime uses WebSockets (Phoenix channel protocol), so auth errors arrive as
 * phx_reply frames rather than HTTP 401 responses.
 */
private fun isInvalidJwtError(json: String): Boolean =
    runCatching {
        val obj = realtimeJson.parseToJsonElement(json) as? JsonObject ?: return@runCatching false
        val isServerReply = obj["event"]?.jsonPrimitive?.content == "phx_reply"
        val reason =
            obj["payload"]
                ?.let { it as? JsonObject }
                ?.get("response")
                ?.let { it as? JsonObject }
                ?.get("reason")
                ?.jsonPrimitive
                ?.content ?: ""
        isServerReply && reason.startsWith("InvalidJWTToken")
    }.getOrDefault(false)
