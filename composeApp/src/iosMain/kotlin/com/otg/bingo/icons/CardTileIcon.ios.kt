package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.balloon_dart
import onthegobingo.composeapp.generated.resources.bar_stool
import onthegobingo.composeapp.generated.resources.bartender
import onthegobingo.composeapp.generated.resources.beach_ball
import onthegobingo.composeapp.generated.resources.beach_towel
import onthegobingo.composeapp.generated.resources.boardwalk_arcade
import onthegobingo.composeapp.generated.resources.carousel_horse
import onthegobingo.composeapp.generated.resources.carousel_music
import onthegobingo.composeapp.generated.resources.cheese_board
import onthegobingo.composeapp.generated.resources.clown_car
import onthegobingo.composeapp.generated.resources.cocktail_umbrella
import onthegobingo.composeapp.generated.resources.cotton_candy
import onthegobingo.composeapp.generated.resources.dessert_sampler
import onthegobingo.composeapp.generated.resources.drink_coaster
import onthegobingo.composeapp.generated.resources.farmers_market
import onthegobingo.composeapp.generated.resources.ferris_wheel
import onthegobingo.composeapp.generated.resources.flip_flops
import onthegobingo.composeapp.generated.resources.food_critic
import onthegobingo.composeapp.generated.resources.food_truck
import onthegobingo.composeapp.generated.resources.funhouse_mirror
import onthegobingo.composeapp.generated.resources.funnel_cake
import onthegobingo.composeapp.generated.resources.gourmet_burger
import onthegobingo.composeapp.generated.resources.happy_hour_menu
import onthegobingo.composeapp.generated.resources.ice_cold_lemonade
import onthegobingo.composeapp.generated.resources.last_call_bell
import onthegobingo.composeapp.generated.resources.log_flume
import onthegobingo.composeapp.generated.resources.margarita_glass
import onthegobingo.composeapp.generated.resources.neon_sign
import onthegobingo.composeapp.generated.resources.olive_skewer
import onthegobingo.composeapp.generated.resources.pier_lights
import onthegobingo.composeapp.generated.resources.popcorn_stand
import onthegobingo.composeapp.generated.resources.prize_booth
import onthegobingo.composeapp.generated.resources.recipe_card
import onthegobingo.composeapp.generated.resources.ring_toss
import onthegobingo.composeapp.generated.resources.roller_coaster
import onthegobingo.composeapp.generated.resources.saltwater_taffy
import onthegobingo.composeapp.generated.resources.sandcastle
import onthegobingo.composeapp.generated.resources.seagull
import onthegobingo.composeapp.generated.resources.seashell
import onthegobingo.composeapp.generated.resources.skee_ball
import onthegobingo.composeapp.generated.resources.sunscreen
import onthegobingo.composeapp.generated.resources.surfboard
import onthegobingo.composeapp.generated.resources.sushi_roll
import onthegobingo.composeapp.generated.resources.tasting_spoon
import onthegobingo.composeapp.generated.resources.tiki_umbrella
import org.jetbrains.compose.resources.painterResource

@Composable
actual fun CardIcon.toPainter(): Painter =
    when (this) {
        // Theme 1 — Carnival
        CardIcon.BALLOON_DART -> painterResource(Res.drawable.balloon_dart)
        CardIcon.FERRIS_WHEEL -> painterResource(Res.drawable.ferris_wheel)
        CardIcon.COTTON_CANDY -> painterResource(Res.drawable.cotton_candy)
        CardIcon.CAROUSEL_HORSE -> painterResource(Res.drawable.carousel_horse)
        CardIcon.CLOWN_CAR -> painterResource(Res.drawable.clown_car)
        CardIcon.FUNHOUSE_MIRROR -> painterResource(Res.drawable.funhouse_mirror)
        CardIcon.POPCORN_STAND -> painterResource(Res.drawable.popcorn_stand)
        CardIcon.PRIZE_BOOTH -> painterResource(Res.drawable.prize_booth)
        CardIcon.RING_TOSS -> painterResource(Res.drawable.ring_toss)
        // Theme 2 — Beach
        CardIcon.BEACH_BALL -> painterResource(Res.drawable.beach_ball)
        CardIcon.SUNSCREEN -> painterResource(Res.drawable.sunscreen)
        CardIcon.SANDCASTLE -> painterResource(Res.drawable.sandcastle)
        CardIcon.SEASHELL -> painterResource(Res.drawable.seashell)
        CardIcon.SURFBOARD -> painterResource(Res.drawable.surfboard)
        CardIcon.FLIP_FLOPS -> painterResource(Res.drawable.flip_flops)
        CardIcon.TIKI_UMBRELLA -> painterResource(Res.drawable.tiki_umbrella)
        CardIcon.ICE_COLD_LEMONADE -> painterResource(Res.drawable.ice_cold_lemonade)
        CardIcon.BEACH_TOWEL -> painterResource(Res.drawable.beach_towel)
        // Theme 3 — Happy Hour
        CardIcon.COCKTAIL_UMBRELLA -> painterResource(Res.drawable.cocktail_umbrella)
        CardIcon.HAPPY_HOUR_MENU -> painterResource(Res.drawable.happy_hour_menu)
        CardIcon.BARTENDER -> painterResource(Res.drawable.bartender)
        CardIcon.NEON_SIGN -> painterResource(Res.drawable.neon_sign)
        CardIcon.MARGARITA_GLASS -> painterResource(Res.drawable.margarita_glass)
        CardIcon.OLIVE_SKEWER -> painterResource(Res.drawable.olive_skewer)
        CardIcon.BAR_STOOL -> painterResource(Res.drawable.bar_stool)
        CardIcon.DRINK_COASTER -> painterResource(Res.drawable.drink_coaster)
        CardIcon.LAST_CALL_BELL -> painterResource(Res.drawable.last_call_bell)
        // Theme 4 — Boardwalk
        CardIcon.BOARDWALK_ARCADE -> painterResource(Res.drawable.boardwalk_arcade)
        CardIcon.FUNNEL_CAKE -> painterResource(Res.drawable.funnel_cake)
        CardIcon.LOG_FLUME -> painterResource(Res.drawable.log_flume)
        CardIcon.SEAGULL -> painterResource(Res.drawable.seagull)
        CardIcon.ROLLER_COASTER -> painterResource(Res.drawable.roller_coaster)
        CardIcon.SALTWATER_TAFFY -> painterResource(Res.drawable.saltwater_taffy)
        CardIcon.SKEE_BALL -> painterResource(Res.drawable.skee_ball)
        CardIcon.PIER_LIGHTS -> painterResource(Res.drawable.pier_lights)
        CardIcon.CAROUSEL_MUSIC -> painterResource(Res.drawable.carousel_music)
        // Theme 5 — Food Festival
        CardIcon.FOOD_TRUCK -> painterResource(Res.drawable.food_truck)
        CardIcon.GOURMET_BURGER -> painterResource(Res.drawable.gourmet_burger)
        CardIcon.SUSHI_ROLL -> painterResource(Res.drawable.sushi_roll)
        CardIcon.FOOD_CRITIC -> painterResource(Res.drawable.food_critic)
        CardIcon.TASTING_SPOON -> painterResource(Res.drawable.tasting_spoon)
        CardIcon.FARMERS_MARKET -> painterResource(Res.drawable.farmers_market)
        CardIcon.RECIPE_CARD -> painterResource(Res.drawable.recipe_card)
        CardIcon.CHEESE_BOARD -> painterResource(Res.drawable.cheese_board)
        CardIcon.DESSERT_SAMPLER -> painterResource(Res.drawable.dessert_sampler)
    }
