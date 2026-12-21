package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.RadioStation
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.MoodArabesk
import com.example.ui.theme.MoodClassic
import com.example.ui.theme.MoodElectronic
import com.example.ui.theme.MoodJazz
import com.example.ui.theme.MoodNews
import com.example.ui.theme.MoodNostalgia
import com.example.ui.theme.MoodPop
import com.example.ui.theme.MoodRock
import com.example.ui.theme.MoodSlow
import com.example.ui.theme.MoodTurku
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurfaceHigh
import kotlin.math.abs

private val MonogramPalette = listOf(
    MoodPop, MoodArabesk, MoodTurku, MoodNews, MoodRock,
    MoodJazz, MoodElectronic, MoodNostalgia, MoodSlow, MoodClassic
)

@Composable
fun StationArtwork(
    station: RadioStation,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    useVinylFallback: Boolean = false,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val accent = remember(station.id) {
        MonogramPalette[abs(station.id.hashCode()) % MonogramPalette.size]
    }
    val initials = remember(station.name) {
        val parts = station.name
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "FM"
        }
    }

    val borderColor = if (isActive) BroadcastAmber else StudioBorder.copy(alpha = 0.65f)
    val borderWidth = if (isActive) 1.5.dp else 1.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(StudioSurfaceHigh)
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (station.faviconUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(station.faviconUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(R.string.cd_station_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    FallbackArtwork(accent, initials, size, useVinylFallback)
                },
                error = {
                    FallbackArtwork(accent, initials, size, useVinylFallback)
                }
            )
        } else {
            FallbackArtwork(accent, initials, size, useVinylFallback)
        }
    }
}

@Composable
private fun FallbackArtwork(
    accent: Color,
    initials: String,
    size: Dp,
    useVinylFallback: Boolean
) {
    if (useVinylFallback) {
        Image(
            painter = painterResource(R.drawable.img_vinyl_studio_1797867456981),
            contentDescription = stringResource(R.string.cd_station_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.85f),
                            accent.copy(alpha = 0.35f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            val fontSize = (size.value * 0.32f).coerceIn(14f, 44f).sp
            Text(
                text = initials,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White.copy(alpha = 0.95f)
            )
        }
    }
}
