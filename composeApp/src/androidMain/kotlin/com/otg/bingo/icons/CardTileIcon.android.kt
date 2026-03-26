package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.ic_balloon_dart
import onthegobingo.composeapp.generated.resources.ic_bar_stool
import onthegobingo.composeapp.generated.resources.ic_bartender
import onthegobingo.composeapp.generated.resources.ic_beach_ball
import onthegobingo.composeapp.generated.resources.ic_beach_towel
import onthegobingo.composeapp.generated.resources.ic_boardwalk_arcade
import onthegobingo.composeapp.generated.resources.ic_carousel_horse
import onthegobingo.composeapp.generated.resources.ic_carousel_music
import onthegobingo.composeapp.generated.resources.ic_cheese_board
import onthegobingo.composeapp.generated.resources.ic_clown_car
import onthegobingo.composeapp.generated.resources.ic_cocktail_umbrella
import onthegobingo.composeapp.generated.resources.ic_cotton_candy
import onthegobingo.composeapp.generated.resources.ic_dessert_sampler
import onthegobingo.composeapp.generated.resources.ic_drink_coaster
import onthegobingo.composeapp.generated.resources.ic_farmers_market
import onthegobingo.composeapp.generated.resources.ic_ferris_wheel
import onthegobingo.composeapp.generated.resources.ic_flip_flops
import onthegobingo.composeapp.generated.resources.ic_food_critic
import onthegobingo.composeapp.generated.resources.ic_food_truck
import onthegobingo.composeapp.generated.resources.ic_funhouse_mirror
import onthegobingo.composeapp.generated.resources.ic_funnel_cake
import onthegobingo.composeapp.generated.resources.ic_gourmet_burger
import onthegobingo.composeapp.generated.resources.ic_happy_hour_menu
import onthegobingo.composeapp.generated.resources.ic_ice_cold_lemonade
import onthegobingo.composeapp.generated.resources.ic_last_call_bell
import onthegobingo.composeapp.generated.resources.ic_log_flume
import onthegobingo.composeapp.generated.resources.ic_margarita_glass
import onthegobingo.composeapp.generated.resources.ic_neon_sign
import onthegobingo.composeapp.generated.resources.ic_olive_skewer
import onthegobingo.composeapp.generated.resources.ic_pier_lights
import onthegobingo.composeapp.generated.resources.ic_popcorn_stand
import onthegobingo.composeapp.generated.resources.ic_prize_booth
import onthegobingo.composeapp.generated.resources.ic_recipe_card
import onthegobingo.composeapp.generated.resources.ic_ring_toss
import onthegobingo.composeapp.generated.resources.ic_roller_coaster
import onthegobingo.composeapp.generated.resources.ic_saltwater_taffy
import onthegobingo.composeapp.generated.resources.ic_sandcastle
import onthegobingo.composeapp.generated.resources.ic_seagull
import onthegobingo.composeapp.generated.resources.ic_seashell
import onthegobingo.composeapp.generated.resources.ic_skee_ball
import onthegobingo.composeapp.generated.resources.ic_sunscreen
import onthegobingo.composeapp.generated.resources.ic_surfboard
import onthegobingo.composeapp.generated.resources.ic_sushi_roll
import onthegobingo.composeapp.generated.resources.ic_tasting_spoon
import onthegobingo.composeapp.generated.resources.ic_tiki_umbrella
import org.jetbrains.compose.resources.painterResource

@Composable
actual fun CardIcon.toPainter(): Painter =
    when (this) {
        // Theme 1 — Carnival
        CardIcon.BALLOON_DART -> painterResource(Res.drawable.ic_balloon_dart)
        CardIcon.FERRIS_WHEEL -> painterResource(Res.drawable.ic_ferris_wheel)
        CardIcon.COTTON_CANDY -> painterResource(Res.drawable.ic_cotton_candy)
        CardIcon.CAROUSEL_HORSE -> painterResource(Res.drawable.ic_carousel_horse)
        CardIcon.CLOWN_CAR -> painterResource(Res.drawable.ic_clown_car)
        CardIcon.FUNHOUSE_MIRROR -> painterResource(Res.drawable.ic_funhouse_mirror)
        CardIcon.POPCORN_STAND -> painterResource(Res.drawable.ic_popcorn_stand)
        CardIcon.PRIZE_BOOTH -> painterResource(Res.drawable.ic_prize_booth)
        CardIcon.RING_TOSS -> painterResource(Res.drawable.ic_ring_toss)
        // Theme 2 — Beach
        CardIcon.BEACH_BALL -> painterResource(Res.drawable.ic_beach_ball)
        CardIcon.SUNSCREEN -> painterResource(Res.drawable.ic_sunscreen)
        CardIcon.SANDCASTLE -> painterResource(Res.drawable.ic_sandcastle)
        CardIcon.SEASHELL -> painterResource(Res.drawable.ic_seashell)
        CardIcon.SURFBOARD -> painterResource(Res.drawable.ic_surfboard)
        CardIcon.FLIP_FLOPS -> painterResource(Res.drawable.ic_flip_flops)
        CardIcon.TIKI_UMBRELLA -> painterResource(Res.drawable.ic_tiki_umbrella)
        CardIcon.ICE_COLD_LEMONADE -> painterResource(Res.drawable.ic_ice_cold_lemonade)
        CardIcon.BEACH_TOWEL -> painterResource(Res.drawable.ic_beach_towel)
        // Theme 3 — Happy Hour
        CardIcon.COCKTAIL_UMBRELLA -> painterResource(Res.drawable.ic_cocktail_umbrella)
        CardIcon.HAPPY_HOUR_MENU -> painterResource(Res.drawable.ic_happy_hour_menu)
        CardIcon.BARTENDER -> painterResource(Res.drawable.ic_bartender)
        CardIcon.NEON_SIGN -> painterResource(Res.drawable.ic_neon_sign)
        CardIcon.MARGARITA_GLASS -> painterResource(Res.drawable.ic_margarita_glass)
        CardIcon.OLIVE_SKEWER -> painterResource(Res.drawable.ic_olive_skewer)
        CardIcon.BAR_STOOL -> painterResource(Res.drawable.ic_bar_stool)
        CardIcon.DRINK_COASTER -> painterResource(Res.drawable.ic_drink_coaster)
        CardIcon.LAST_CALL_BELL -> painterResource(Res.drawable.ic_last_call_bell)
        // Theme 4 — Boardwalk
        CardIcon.BOARDWALK_ARCADE -> painterResource(Res.drawable.ic_boardwalk_arcade)
        CardIcon.FUNNEL_CAKE -> painterResource(Res.drawable.ic_funnel_cake)
        CardIcon.LOG_FLUME -> painterResource(Res.drawable.ic_log_flume)
        CardIcon.SEAGULL -> painterResource(Res.drawable.ic_seagull)
        CardIcon.ROLLER_COASTER -> painterResource(Res.drawable.ic_roller_coaster)
        CardIcon.SALTWATER_TAFFY -> painterResource(Res.drawable.ic_saltwater_taffy)
        CardIcon.SKEE_BALL -> painterResource(Res.drawable.ic_skee_ball)
        CardIcon.PIER_LIGHTS -> painterResource(Res.drawable.ic_pier_lights)
        CardIcon.CAROUSEL_MUSIC -> painterResource(Res.drawable.ic_carousel_music)
        // Theme 5 — Food Festival
        CardIcon.FOOD_TRUCK -> painterResource(Res.drawable.ic_food_truck)
        CardIcon.GOURMET_BURGER -> painterResource(Res.drawable.ic_gourmet_burger)
        CardIcon.SUSHI_ROLL -> painterResource(Res.drawable.ic_sushi_roll)
        CardIcon.FOOD_CRITIC -> painterResource(Res.drawable.ic_food_critic)
        CardIcon.TASTING_SPOON -> painterResource(Res.drawable.ic_tasting_spoon)
        CardIcon.FARMERS_MARKET -> painterResource(Res.drawable.ic_farmers_market)
        CardIcon.RECIPE_CARD -> painterResource(Res.drawable.ic_recipe_card)
        CardIcon.CHEESE_BOARD -> painterResource(Res.drawable.ic_cheese_board)
        CardIcon.DESSERT_SAMPLER -> painterResource(Res.drawable.ic_dessert_sampler)
    }
