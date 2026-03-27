package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.otg.bingo.model.CardTile

enum class CardIcon {
    // Theme 1 — Carnival
    FERRIS_WHEEL,
    COTTON_CANDY,
    BALLOON_DART,
    CAROUSEL_HORSE,
    CLOWN_CAR,
    FUNHOUSE_MIRROR,
    POPCORN_STAND,
    PRIZE_BOOTH,
    RING_TOSS,

    // Theme 2 — Beach
    BEACH_BALL,
    SUNSCREEN,
    SANDCASTLE,
    SEASHELL,
    SURFBOARD,
    FLIP_FLOPS,
    TIKI_UMBRELLA,
    ICE_COLD_LEMONADE,
    BEACH_TOWEL,

    // Theme 3 — Happy Hour
    COCKTAIL_UMBRELLA,
    HAPPY_HOUR_MENU,
    BARTENDER,
    NEON_SIGN,
    MARGARITA_GLASS,
    OLIVE_SKEWER,
    BAR_STOOL,
    DRINK_COASTER,
    LAST_CALL_BELL,

    // Theme 4 — Boardwalk
    BOARDWALK_ARCADE,
    FUNNEL_CAKE,
    LOG_FLUME,
    SEAGULL,
    ROLLER_COASTER,
    SALTWATER_TAFFY,
    SKEE_BALL,
    PIER_LIGHTS,
    CAROUSEL_MUSIC,

    // Theme 5 — Food Festival
    FOOD_TRUCK,
    GOURMET_BURGER,
    SUSHI_ROLL,
    FOOD_CRITIC,
    TASTING_SPOON,
    FARMERS_MARKET,
    RECIPE_CARD,
    CHEESE_BOARD,
    DESSERT_SAMPLER,
}

@Composable
expect fun CardIcon.toPainter(): Painter

fun CardTile.toIcon(): CardIcon =
    when (tileName.trim().lowercase()) {
        // Theme 1 — Carnival
        "balloon dart" -> CardIcon.BALLOON_DART
        "ferris wheel" -> CardIcon.FERRIS_WHEEL
        "cotton candy" -> CardIcon.COTTON_CANDY
        "ring toss" -> CardIcon.RING_TOSS
        "clown car" -> CardIcon.CLOWN_CAR
        "popcorn stand" -> CardIcon.POPCORN_STAND
        "carousel horse" -> CardIcon.CAROUSEL_HORSE
        "funhouse mirror" -> CardIcon.FUNHOUSE_MIRROR
        "prize booth" -> CardIcon.PRIZE_BOOTH
        // Theme 2 — Beach
        "beach ball" -> CardIcon.BEACH_BALL
        "sunscreen" -> CardIcon.SUNSCREEN
        "sandcastle" -> CardIcon.SANDCASTLE
        "seashell" -> CardIcon.SEASHELL
        "surfboard" -> CardIcon.SURFBOARD
        "flip flops" -> CardIcon.FLIP_FLOPS
        "tiki umbrella" -> CardIcon.TIKI_UMBRELLA
        "ice cold lemonade" -> CardIcon.ICE_COLD_LEMONADE
        "beach towel" -> CardIcon.BEACH_TOWEL
        // Theme 3 — Happy Hour
        "cocktail umbrella" -> CardIcon.COCKTAIL_UMBRELLA
        "happy hour menu" -> CardIcon.HAPPY_HOUR_MENU
        "bartender" -> CardIcon.BARTENDER
        "neon sign" -> CardIcon.NEON_SIGN
        "margarita glass" -> CardIcon.MARGARITA_GLASS
        "olive skewer" -> CardIcon.OLIVE_SKEWER
        "bar stool" -> CardIcon.BAR_STOOL
        "drink coaster" -> CardIcon.DRINK_COASTER
        "last call bell" -> CardIcon.LAST_CALL_BELL
        // Theme 4 — Boardwalk
        "boardwalk arcade" -> CardIcon.BOARDWALK_ARCADE
        "funnel cake" -> CardIcon.FUNNEL_CAKE
        "log flume" -> CardIcon.LOG_FLUME
        "seagull" -> CardIcon.SEAGULL
        "roller coaster" -> CardIcon.ROLLER_COASTER
        "saltwater taffy" -> CardIcon.SALTWATER_TAFFY
        "skee ball" -> CardIcon.SKEE_BALL
        "pier lights" -> CardIcon.PIER_LIGHTS
        "carousel music" -> CardIcon.CAROUSEL_MUSIC
        // Theme 5 — Food Festival
        "food truck" -> CardIcon.FOOD_TRUCK
        "gourmet burger" -> CardIcon.GOURMET_BURGER
        "sushi roll" -> CardIcon.SUSHI_ROLL
        "food critic" -> CardIcon.FOOD_CRITIC
        "tasting spoon" -> CardIcon.TASTING_SPOON
        "farmers market" -> CardIcon.FARMERS_MARKET
        "recipe card" -> CardIcon.RECIPE_CARD
        "cheese board" -> CardIcon.CHEESE_BOARD
        "dessert sampler" -> CardIcon.DESSERT_SAMPLER
        else -> CardIcon.BALLOON_DART
    }
