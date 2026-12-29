package com.otg.bingo.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.unit.dp
import com.otg.bingo.media.MediaPickerSheet
import com.otg.bingo.media.rememberMediaPicker
import com.otg.bingo.navigation.BrandingTopBar
import com.otg.bingo.util.loggi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel = koinInject(),
    onClose: () -> Unit,
    onSignedOut: () -> Unit,
    onManageSubscription: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val signOutScope = rememberCoroutineScope()
    val uploadScope = rememberCoroutineScope()

    val currentUser by settingsViewModel.authRepository.currentUser().collectAsState(null)
    val uploadState by settingsViewModel.uploadState.collectAsState()

    var showMediaSheet by remember { mutableStateOf(false) }

    val mediaPicker =
        rememberMediaPicker { bytes ->
            if (bytes != null) {
                uploadScope.launch {
                    loggi("upload scope bytes: $bytes")
                    settingsViewModel.uploadProfilePicture(bytes)
                }
            }
        }

    // region events
    LaunchedEffect(settingsViewModel) {
        settingsViewModel.events.collect { event ->
            when (event) {
                is SettingsViewModel.SettingsUiEvent.SignOutSuccessMessage -> {
                    launch {
                        withTimeoutOrNull(1000) {
                            snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Indefinite)
                        }
                        onSignedOut()
                    }
                }
                is SettingsViewModel.SettingsUiEvent.ShowErrorMessage ->
                    snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BrandingTopBar {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        SettingsContent(
            paddingValues = paddingValues,
            avatarUrl = (uploadState as? SettingsViewModel.UploadState.Success)?.avatarUrl ?: currentUser?.avatarUrl,
            uploadState = uploadState,
            onAvatarClick = { showMediaSheet = true },
            onSignOut = { signOutScope.launch { settingsViewModel.signOut() } },
            onManageSubscription = onManageSubscription,
        )
    }

    if (showMediaSheet) {
        loggi("showMediaSheet: ")
        MediaPickerSheet(
            onDismiss = { showMediaSheet = false },
            onSourceSelected = { source -> mediaPicker.launch(source) },
        )
    }
}

@Composable
internal fun SettingsContent(
    paddingValues: PaddingValues,
    avatarUrl: String?,
    uploadState: SettingsViewModel.UploadState,
    onAvatarClick: () -> Unit,
    onSignOut: () -> Unit,
    onManageSubscription: () -> Unit = {},
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))

        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier =
                    Modifier.clickable { onAvatarClick() },
                contentAlignment = Alignment.Center,
            ) {
                coil3.compose.AsyncImage(
                    modifier =
                        Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
                    contentScale = Crop,
                    model = avatarUrl,
                    fallback =
                        com.otg.bingo.icons
                            .defaultAvatarPainter(),
                    contentDescription = "Profile picture",
                )
                if (uploadState is SettingsViewModel.UploadState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                }
            }
            Box(
                modifier =
                    Modifier
                        .size(28.dp)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { onAvatarClick() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Change profile picture",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        TextButton(onClick = onManageSubscription) {
            Text("Manage subscription")
        }

        TextButton(onClick = onSignOut) {
            Text("Sign out")
        }
    }
}
