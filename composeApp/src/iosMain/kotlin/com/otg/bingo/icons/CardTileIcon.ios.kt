package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.al_fresco_dining
import onthegobingo.composeapp.generated.resources.alcohol
import onthegobingo.composeapp.generated.resources.baby_stroller
import onthegobingo.composeapp.generated.resources.balloon_dart
import onthegobingo.composeapp.generated.resources.bar_snacks
import onthegobingo.composeapp.generated.resources.bar_stool
import onthegobingo.composeapp.generated.resources.bartender
import onthegobingo.composeapp.generated.resources.beach_ball
import onthegobingo.composeapp.generated.resources.beach_towel
import onthegobingo.composeapp.generated.resources.boardwalk_arcade
import onthegobingo.composeapp.generated.resources.boardwalk_fries
import onthegobingo.composeapp.generated.resources.brick_oven
import onthegobingo.composeapp.generated.resources.briefcase
import onthegobingo.composeapp.generated.resources.broken_glass
import onthegobingo.composeapp.generated.resources.broken_sunglasses
import onthegobingo.composeapp.generated.resources.business_casual
import onthegobingo.composeapp.generated.resources.carousel_horse
import onthegobingo.composeapp.generated.resources.carousel_music
import onthegobingo.composeapp.generated.resources.cat
import onthegobingo.composeapp.generated.resources.chalkboard_menu
import onthegobingo.composeapp.generated.resources.champagne
import onthegobingo.composeapp.generated.resources.cheese_board
import onthegobingo.composeapp.generated.resources.cheesesteak
import onthegobingo.composeapp.generated.resources.chefs_table
import onthegobingo.composeapp.generated.resources.clown
import onthegobingo.composeapp.generated.resources.clown_car
import onthegobingo.composeapp.generated.resources.cocktail_umbrella
import onthegobingo.composeapp.generated.resources.corn_dog
import onthegobingo.composeapp.generated.resources.cotton_candy
import onthegobingo.composeapp.generated.resources.crab
import onthegobingo.composeapp.generated.resources.craft_cocktail
import onthegobingo.composeapp.generated.resources.dessert_sampler
import onthegobingo.composeapp.generated.resources.dog
import onthegobingo.composeapp.generated.resources.drink_coaster
import onthegobingo.composeapp.generated.resources.drink_with_foam
import onthegobingo.composeapp.generated.resources.duct_tape
import onthegobingo.composeapp.generated.resources.expensive_watch
import onthegobingo.composeapp.generated.resources.face_painting
import onthegobingo.composeapp.generated.resources.farmers_market
import onthegobingo.composeapp.generated.resources.ferris_wheel
import onthegobingo.composeapp.generated.resources.flip_flops
import onthegobingo.composeapp.generated.resources.food_critic
import onthegobingo.composeapp.generated.resources.food_truck
import onthegobingo.composeapp.generated.resources.french_fry_stand
import onthegobingo.composeapp.generated.resources.fried_oreos
import onthegobingo.composeapp.generated.resources.fruity_beverage
import onthegobingo.composeapp.generated.resources.funhouse_mirror
import onthegobingo.composeapp.generated.resources.funnel_cake
import onthegobingo.composeapp.generated.resources.goldfish_bowl
import onthegobingo.composeapp.generated.resources.gourmet_burger
import onthegobingo.composeapp.generated.resources.happy_hour_bites
import onthegobingo.composeapp.generated.resources.happy_hour_menu
import onthegobingo.composeapp.generated.resources.happy_hour_sign
import onthegobingo.composeapp.generated.resources.hermit_crab
import onthegobingo.composeapp.generated.resources.high_heels
import onthegobingo.composeapp.generated.resources.hot_dog_vendor
import onthegobingo.composeapp.generated.resources.ice_cold_lemonade
import onthegobingo.composeapp.generated.resources.ice_cream_cone
import onthegobingo.composeapp.generated.resources.jellyfish
import onthegobingo.composeapp.generated.resources.last_call_bell
import onthegobingo.composeapp.generated.resources.log_flume
import onthegobingo.composeapp.generated.resources.loosened_tie
import onthegobingo.composeapp.generated.resources.margarita_glass
import onthegobingo.composeapp.generated.resources.matches
import onthegobingo.composeapp.generated.resources.mini_golf
import onthegobingo.composeapp.generated.resources.neon_sign
import onthegobingo.composeapp.generated.resources.olive_skewer
import onthegobingo.composeapp.generated.resources.oysters
import onthegobingo.composeapp.generated.resources.paddleboard
import onthegobingo.composeapp.generated.resources.pier_lights
import onthegobingo.composeapp.generated.resources.pitcher_of_beer
import onthegobingo.composeapp.generated.resources.pitcher_of_margaritas
import onthegobingo.composeapp.generated.resources.pizza
import onthegobingo.composeapp.generated.resources.pizza_slice
import onthegobingo.composeapp.generated.resources.political_tshirt
import onthegobingo.composeapp.generated.resources.popcorn_stand
import onthegobingo.composeapp.generated.resources.prix_fixe_menu
import onthegobingo.composeapp.generated.resources.prize_booth
import onthegobingo.composeapp.generated.resources.raft
import onthegobingo.composeapp.generated.resources.recipe_card
import onthegobingo.composeapp.generated.resources.red_cooler
import onthegobingo.composeapp.generated.resources.retro_car
import onthegobingo.composeapp.generated.resources.ring_toss
import onthegobingo.composeapp.generated.resources.roller_coaster
import onthegobingo.composeapp.generated.resources.saltwater_taffy
import onthegobingo.composeapp.generated.resources.sandcastle
import onthegobingo.composeapp.generated.resources.seagull
import onthegobingo.composeapp.generated.resources.seashell
import onthegobingo.composeapp.generated.resources.seasonal_menu
import onthegobingo.composeapp.generated.resources.seaweed
import onthegobingo.composeapp.generated.resources.shark
import onthegobingo.composeapp.generated.resources.shooting_game
import onthegobingo.composeapp.generated.resources.shots
import onthegobingo.composeapp.generated.resources.skee_ball
import onthegobingo.composeapp.generated.resources.slushie
import onthegobingo.composeapp.generated.resources.socks_with_sandals
import onthegobingo.composeapp.generated.resources.sourdough_bread
import onthegobingo.composeapp.generated.resources.suit_and_tie
import onthegobingo.composeapp.generated.resources.sunburn
import onthegobingo.composeapp.generated.resources.sunscreen
import onthegobingo.composeapp.generated.resources.surfboard
import onthegobingo.composeapp.generated.resources.sushi_roll
import onthegobingo.composeapp.generated.resources.swings
import onthegobingo.composeapp.generated.resources.tandem_bike
import onthegobingo.composeapp.generated.resources.tasting_spoon
import onthegobingo.composeapp.generated.resources.tent
import onthegobingo.composeapp.generated.resources.tiki_umbrella
import onthegobingo.composeapp.generated.resources.tilt_a_whirl
import onthegobingo.composeapp.generated.resources.tip_jar
import onthegobingo.composeapp.generated.resources.truffle_oil
import onthegobingo.composeapp.generated.resources.very_large_stuffed_animal
import onthegobingo.composeapp.generated.resources.wagon
import onthegobingo.composeapp.generated.resources.watermelon
import onthegobingo.composeapp.generated.resources.white_tablecloth
import onthegobingo.composeapp.generated.resources.wine_flight
import onthegobingo.composeapp.generated.resources.xl_stuffed_animal
import onthegobingo.composeapp.generated.resources.yellow_umbrella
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
        CardIcon.VERY_LARGE_STUFFED_ANIMAL -> painterResource(Res.drawable.very_large_stuffed_animal)
        CardIcon.DUCT_TAPE -> painterResource(Res.drawable.duct_tape)
        CardIcon.SWINGS -> painterResource(Res.drawable.swings)
        CardIcon.CLOWN -> painterResource(Res.drawable.clown)
        CardIcon.SHOOTING_GAME -> painterResource(Res.drawable.shooting_game)
        CardIcon.FRIED_OREOS -> painterResource(Res.drawable.fried_oreos)
        CardIcon.HOT_DOG_VENDOR -> painterResource(Res.drawable.hot_dog_vendor)
        CardIcon.FRENCH_FRY_STAND -> painterResource(Res.drawable.french_fry_stand)
        CardIcon.SLUSHIE -> painterResource(Res.drawable.slushie)
        CardIcon.FRUITY_BEVERAGE -> painterResource(Res.drawable.fruity_beverage)
        CardIcon.POLITICAL_TSHIRT -> painterResource(Res.drawable.political_tshirt)
        CardIcon.TILT_A_WHIRL -> painterResource(Res.drawable.tilt_a_whirl)
        CardIcon.FACE_PAINTING -> painterResource(Res.drawable.face_painting)
        CardIcon.GOLDFISH_BOWL -> painterResource(Res.drawable.goldfish_bowl)
        CardIcon.CORN_DOG -> painterResource(Res.drawable.corn_dog)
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
        CardIcon.SUNBURN -> painterResource(Res.drawable.sunburn)
        CardIcon.SOCKS_WITH_SANDALS -> painterResource(Res.drawable.socks_with_sandals)
        CardIcon.ALCOHOL -> painterResource(Res.drawable.alcohol)
        CardIcon.WATERMELON -> painterResource(Res.drawable.watermelon)
        CardIcon.PIZZA -> painterResource(Res.drawable.pizza)
        CardIcon.RED_COOLER -> painterResource(Res.drawable.red_cooler)
        CardIcon.WAGON -> painterResource(Res.drawable.wagon)
        CardIcon.YELLOW_UMBRELLA -> painterResource(Res.drawable.yellow_umbrella)
        CardIcon.SEAWEED -> painterResource(Res.drawable.seaweed)
        CardIcon.JELLYFISH -> painterResource(Res.drawable.jellyfish)
        CardIcon.CRAB -> painterResource(Res.drawable.crab)
        CardIcon.RAFT -> painterResource(Res.drawable.raft)
        CardIcon.BABY_STROLLER -> painterResource(Res.drawable.baby_stroller)
        CardIcon.TENT -> painterResource(Res.drawable.tent)
        CardIcon.BROKEN_SUNGLASSES -> painterResource(Res.drawable.broken_sunglasses)
        CardIcon.PADDLEBOARD -> painterResource(Res.drawable.paddleboard)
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
        CardIcon.WINE_FLIGHT -> painterResource(Res.drawable.wine_flight)
        CardIcon.MATCHES -> painterResource(Res.drawable.matches)
        CardIcon.PITCHER_OF_BEER -> painterResource(Res.drawable.pitcher_of_beer)
        CardIcon.BAR_SNACKS -> painterResource(Res.drawable.bar_snacks)
        CardIcon.PITCHER_OF_MARGARITAS -> painterResource(Res.drawable.pitcher_of_margaritas)
        CardIcon.CHAMPAGNE -> painterResource(Res.drawable.champagne)
        CardIcon.SHOTS -> painterResource(Res.drawable.shots)
        CardIcon.BUSINESS_CASUAL -> painterResource(Res.drawable.business_casual)
        CardIcon.SUIT_AND_TIE -> painterResource(Res.drawable.suit_and_tie)
        CardIcon.BRIEFCASE -> painterResource(Res.drawable.briefcase)
        CardIcon.EXPENSIVE_WATCH -> painterResource(Res.drawable.expensive_watch)
        CardIcon.LOOSENED_TIE -> painterResource(Res.drawable.loosened_tie)
        CardIcon.HIGH_HEELS -> painterResource(Res.drawable.high_heels)
        CardIcon.BROKEN_GLASS -> painterResource(Res.drawable.broken_glass)
        CardIcon.HAPPY_HOUR_SIGN -> painterResource(Res.drawable.happy_hour_sign)
        CardIcon.TIP_JAR -> painterResource(Res.drawable.tip_jar)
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
        CardIcon.XL_STUFFED_ANIMAL -> painterResource(Res.drawable.xl_stuffed_animal)
        CardIcon.PIZZA_SLICE -> painterResource(Res.drawable.pizza_slice)
        CardIcon.ICE_CREAM_CONE -> painterResource(Res.drawable.ice_cream_cone)
        CardIcon.BOARDWALK_FRIES -> painterResource(Res.drawable.boardwalk_fries)
        CardIcon.SHARK -> painterResource(Res.drawable.shark)
        CardIcon.MINI_GOLF -> painterResource(Res.drawable.mini_golf)
        CardIcon.RETRO_CAR -> painterResource(Res.drawable.retro_car)
        CardIcon.TANDEM_BIKE -> painterResource(Res.drawable.tandem_bike)
        CardIcon.DOG -> painterResource(Res.drawable.dog)
        CardIcon.CAT -> painterResource(Res.drawable.cat)
        CardIcon.HERMIT_CRAB -> painterResource(Res.drawable.hermit_crab)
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
        CardIcon.TRUFFLE_OIL -> painterResource(Res.drawable.truffle_oil)
        CardIcon.DRINK_WITH_FOAM -> painterResource(Res.drawable.drink_with_foam)
        CardIcon.SEASONAL_MENU -> painterResource(Res.drawable.seasonal_menu)
        CardIcon.HAPPY_HOUR_BITES -> painterResource(Res.drawable.happy_hour_bites)
        CardIcon.PRIX_FIXE_MENU -> painterResource(Res.drawable.prix_fixe_menu)
        CardIcon.CHEFS_TABLE -> painterResource(Res.drawable.chefs_table)
        CardIcon.AL_FRESCO_DINING -> painterResource(Res.drawable.al_fresco_dining)
        CardIcon.CHEESESTEAK -> painterResource(Res.drawable.cheesesteak)
        CardIcon.BRICK_OVEN -> painterResource(Res.drawable.brick_oven)
        CardIcon.WHITE_TABLECLOTH -> painterResource(Res.drawable.white_tablecloth)
        CardIcon.CHALKBOARD_MENU -> painterResource(Res.drawable.chalkboard_menu)
        CardIcon.SOURDOUGH_BREAD -> painterResource(Res.drawable.sourdough_bread)
        CardIcon.OYSTERS -> painterResource(Res.drawable.oysters)
        CardIcon.CRAFT_COCKTAIL -> painterResource(Res.drawable.craft_cocktail)
    }
