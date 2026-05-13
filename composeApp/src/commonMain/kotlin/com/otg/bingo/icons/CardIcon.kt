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
    VERY_LARGE_STUFFED_ANIMAL,
    DUCT_TAPE,
    SWINGS,
    CLOWN,
    SHOOTING_GAME,
    FRIED_OREOS,
    HOT_DOG_VENDOR,
    FRENCH_FRY_STAND,
    SLUSHIE,
    FRUITY_BEVERAGE,
    POLITICAL_TSHIRT,
    TILT_A_WHIRL,
    FACE_PAINTING,
    GOLDFISH_BOWL,
    CORN_DOG,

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
    SUNBURN,
    SOCKS_WITH_SANDALS,
    ALCOHOL,
    WATERMELON,
    PIZZA,
    RED_COOLER,
    WAGON,
    YELLOW_UMBRELLA,
    SEAWEED,
    JELLYFISH,
    CRAB,
    RAFT,
    BABY_STROLLER,
    TENT,
    BROKEN_SUNGLASSES,
    PADDLEBOARD,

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
    WINE_FLIGHT,
    MATCHES,
    PITCHER_OF_BEER,
    BAR_SNACKS,
    PITCHER_OF_MARGARITAS,
    CHAMPAGNE,
    SHOTS,
    BUSINESS_CASUAL,
    SUIT_AND_TIE,
    BRIEFCASE,
    EXPENSIVE_WATCH,
    LOOSENED_TIE,
    HIGH_HEELS,
    BROKEN_GLASS,
    HAPPY_HOUR_SIGN,
    TIP_JAR,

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
    XL_STUFFED_ANIMAL,
    PIZZA_SLICE,
    ICE_CREAM_CONE,
    BOARDWALK_FRIES,
    SHARK,
    MINI_GOLF,
    RETRO_CAR,
    TANDEM_BIKE,
    DOG,
    CAT,
    HERMIT_CRAB,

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
    TRUFFLE_OIL,
    DRINK_WITH_FOAM,
    SEASONAL_MENU,
    HAPPY_HOUR_BITES,
    PRIX_FIXE_MENU,
    CHEFS_TABLE,
    AL_FRESCO_DINING,
    CHEESESTEAK,
    BRICK_OVEN,
    WHITE_TABLECLOTH,
    CHALKBOARD_MENU,
    SOURDOUGH_BREAD,
    OYSTERS,
    CRAFT_COCKTAIL,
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
        "very large stuffed animal" -> CardIcon.VERY_LARGE_STUFFED_ANIMAL
        "duct tape" -> CardIcon.DUCT_TAPE
        "swings" -> CardIcon.SWINGS
        "a clown" -> CardIcon.CLOWN
        "a shooting game" -> CardIcon.SHOOTING_GAME
        "funnel cake" -> CardIcon.FUNNEL_CAKE
        "fried oreos" -> CardIcon.FRIED_OREOS
        "hot dog vendor" -> CardIcon.HOT_DOG_VENDOR
        "french fry stand" -> CardIcon.FRENCH_FRY_STAND
        "a slushie" -> CardIcon.SLUSHIE
        "a fruity beverage" -> CardIcon.FRUITY_BEVERAGE
        "a political t-shirt" -> CardIcon.POLITICAL_TSHIRT
        "tilt-a-whirl" -> CardIcon.TILT_A_WHIRL
        "face painting" -> CardIcon.FACE_PAINTING
        "goldfish bowl" -> CardIcon.GOLDFISH_BOWL
        "corn dog" -> CardIcon.CORN_DOG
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
        "someone with a sunburn" -> CardIcon.SUNBURN
        "socks with sandals" -> CardIcon.SOCKS_WITH_SANDALS
        "alcohol" -> CardIcon.ALCOHOL
        "watermelon" -> CardIcon.WATERMELON
        "a pizza" -> CardIcon.PIZZA
        "a red cooler" -> CardIcon.RED_COOLER
        "a wagon" -> CardIcon.WAGON
        "a yellow umbrella" -> CardIcon.YELLOW_UMBRELLA
        "seaweed" -> CardIcon.SEAWEED
        "jellyfish" -> CardIcon.JELLYFISH
        "a crab" -> CardIcon.CRAB
        "a raft" -> CardIcon.RAFT
        "a baby stroller" -> CardIcon.BABY_STROLLER
        "a tent" -> CardIcon.TENT
        "broken sunglasses" -> CardIcon.BROKEN_SUNGLASSES
        "paddleboard" -> CardIcon.PADDLEBOARD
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
        "wine flight" -> CardIcon.WINE_FLIGHT
        "matches" -> CardIcon.MATCHES
        "pitcher of beer" -> CardIcon.PITCHER_OF_BEER
        "bar snacks" -> CardIcon.BAR_SNACKS
        "pitcher of margaritas" -> CardIcon.PITCHER_OF_MARGARITAS
        "champagne" -> CardIcon.CHAMPAGNE
        "shots" -> CardIcon.SHOTS
        "business casual" -> CardIcon.BUSINESS_CASUAL
        "suit and tie" -> CardIcon.SUIT_AND_TIE
        "briefcase" -> CardIcon.BRIEFCASE
        "expensive wrist watch" -> CardIcon.EXPENSIVE_WATCH
        "loosened neck tie" -> CardIcon.LOOSENED_TIE
        "high heels" -> CardIcon.HIGH_HEELS
        "broken glass" -> CardIcon.BROKEN_GLASS
        "happy hour sign" -> CardIcon.HAPPY_HOUR_SIGN
        "tip jar" -> CardIcon.TIP_JAR
        // Theme 4 — Boardwalk
        "boardwalk arcade" -> CardIcon.BOARDWALK_ARCADE
        "log flume" -> CardIcon.LOG_FLUME
        "seagull" -> CardIcon.SEAGULL
        "roller coaster" -> CardIcon.ROLLER_COASTER
        "saltwater taffy" -> CardIcon.SALTWATER_TAFFY
        "skee ball" -> CardIcon.SKEE_BALL
        "pier lights" -> CardIcon.PIER_LIGHTS
        "carousel music" -> CardIcon.CAROUSEL_MUSIC
        "xl stuffed animal" -> CardIcon.XL_STUFFED_ANIMAL
        "pizza slice" -> CardIcon.PIZZA_SLICE
        "ice cream cone" -> CardIcon.ICE_CREAM_CONE
        "boardwalk fries" -> CardIcon.BOARDWALK_FRIES
        "something with a shark on it" -> CardIcon.SHARK
        "mini-golf" -> CardIcon.MINI_GOLF
        "a retro car" -> CardIcon.RETRO_CAR
        "tandem bike" -> CardIcon.TANDEM_BIKE
        "a dog" -> CardIcon.DOG
        "a cat" -> CardIcon.CAT
        "a hermit crab" -> CardIcon.HERMIT_CRAB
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
        "truffle oil" -> CardIcon.TRUFFLE_OIL
        "drink with foam" -> CardIcon.DRINK_WITH_FOAM
        "seasonal menu" -> CardIcon.SEASONAL_MENU
        "happy hour bites" -> CardIcon.HAPPY_HOUR_BITES
        "prix fixe menu" -> CardIcon.PRIX_FIXE_MENU
        "chef's table" -> CardIcon.CHEFS_TABLE
        "al fresco dining" -> CardIcon.AL_FRESCO_DINING
        "cheesesteak" -> CardIcon.CHEESESTEAK
        "brick oven" -> CardIcon.BRICK_OVEN
        "white tablecloth" -> CardIcon.WHITE_TABLECLOTH
        "chalkboard menu" -> CardIcon.CHALKBOARD_MENU
        "sourdough bread" -> CardIcon.SOURDOUGH_BREAD
        "oysters" -> CardIcon.OYSTERS
        "craft cocktail" -> CardIcon.CRAFT_COCKTAIL
        else -> CardIcon.BALLOON_DART
    }
