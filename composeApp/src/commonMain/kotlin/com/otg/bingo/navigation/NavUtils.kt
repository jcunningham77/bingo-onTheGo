package com.otg.bingo.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otg.bingo.icons.defaultAvatarPainter
import com.otg.bingo.util.loggi
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.bingo_otg_banner
import onthegobingo.composeapp.generated.resources.brand_banner_bingo_ellipses_text
import onthegobingo.composeapp.generated.resources.brand_banner_on_the_go_text
import onthegobingo.composeapp.generated.resources.brand_banner_text
import onthegobingo.composeapp.generated.resources.luckiest_guy
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.Font as ResFont

@Composable
expect fun SystemBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)

@Composable
expect fun NavigateToSignIn()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandingTopBar(navigationIcon: @Composable (() -> Unit) = {}) {
    CenterAlignedTopAppBar(
        modifier = Modifier.padding(top = 5.dp),
        title = { BrandBannerText(MaterialTheme.colorScheme.primary) },
        navigationIcon = navigationIcon,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandingTopBarWithAvatar(
    avatarUrl: String?,
    onClick: () -> Unit = {},
) {
    loggi("BrandingTopBar: avatarUrl $avatarUrl, onClick = $onClick")
    CenterAlignedTopAppBar(
        modifier = Modifier.padding(top = 5.dp),
        title = { BrandBannerText(MaterialTheme.colorScheme.primary) },
        navigationIcon = {
            Box(modifier = Modifier.padding(start = 15.dp)) {
                Avatar(avatarUrl, onClick)
            }
        },
    )
}

@Composable
fun Avatar(
    avatarUrl: String?,
    onClick: () -> Unit = {},
) {
    loggi("avatarUrl = $avatarUrl")

    Box(
        modifier =
            Modifier.clickable { onClick() },
    ) {
        coil3.compose.AsyncImage(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
            // A blank (not null) avatarUrl - e.g. from an OAuth provider that returns "" rather than
            // omitting the field for a user with no profile photo - would otherwise be treated as a
            // real URL, fail to load, and (since `error` wasn't set) render nothing instead of falling
            // back to the default avatar.
            model = avatarUrl?.takeIf { it.isNotBlank() },
            contentScale = Crop,
            fallback = defaultAvatarPainter(),
            error = defaultAvatarPainter(),
            contentDescription = "User avatar",
        )
    }
}

@Composable
fun BrandBanner() =
    Image(
        painter = painterResource(Res.drawable.bingo_otg_banner),
        contentDescription = null,
        modifier = Modifier.size(height = 50.dp, width = 225.dp),
        contentScale = ContentScale.Fit,
    )

@Composable
fun BrandBannerText(textColor: Color = MaterialTheme.colorScheme.primary) {
    val luckiestGuy = FontFamily(ResFont(Res.font.luckiest_guy))
    Text(
        text = stringResource(Res.string.brand_banner_text),
        // offset compensates for Luckiest Guy's large ascender metrics that push the
        // visible glyph above the true vertical center of the text bounding box
        modifier = Modifier.offset(y = 4.dp, x = 4.dp),
        style =
            TextStyle(
                fontFamily = luckiestGuy,
                fontSize = 28.sp,
                color = textColor,
                lineHeight = 28.sp,
                lineHeightStyle =
                    LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both,
                    ),
            ),
    )
}

@Composable
fun BrandBannerStackedText(textColor: Color = MaterialTheme.colorScheme.primary) {
    val luckiestGuy = FontFamily(ResFont(Res.font.luckiest_guy))
    Column {
        Text(
            text = stringResource(Res.string.brand_banner_bingo_ellipses_text),
            style =
                TextStyle(
                    fontFamily = luckiestGuy,
                    fontSize = 28.sp,
                    color = textColor,
                ),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.brand_banner_on_the_go_text),
            Modifier.align(Alignment.End),
            style =
                TextStyle(
                    fontFamily = luckiestGuy,
                    fontSize = 20.sp,
                    color = textColor,
                ),
        )
    }
}
