package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlaybackStatus
import com.example.model.RadioStation
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MutedStone
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@Composable
fun StationRowCard(
    station: RadioStation,
    isCurrent: Boolean,
    playbackStatus: PlaybackStatus,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isCurrent) BroadcastAmberContainer.copy(alpha = 0.55f) else StudioSurface,
        label = "station_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isCurrent) BroadcastAmber.copy(alpha = 0.65f) else StudioBorder.copy(alpha = 0.45f),
        label = "station_card_border"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                StationArtwork(
                    station = station,
                    size = 54.dp,
                    cornerRadius = 14.dp,
                    isActive = isCurrent
                )
                if (isCurrent && playbackStatus == PlaybackStatus.BUFFERING) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = BroadcastAmber,
                            strokeWidth = 2.2.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCurrent && playbackStatus == PlaybackStatus.PLAYING) {
                        EqualizerBars(
                            isPlaying = true,
                            modifier = Modifier
                                .width(14.dp)
                                .height(12.dp),
                            barCount = 3,
                            barColor = BroadcastAmber
                        )
                    }
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCurrent) BroadcastAmberLight else WarmWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${station.primaryGenre} • ${station.subtitleLocation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(StudioSurfaceHigh, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = station.technicalBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedStone
                        )
                    }
                    if (isCurrent && playbackStatus == PlaybackStatus.PLAYING) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(LiveCrimson, CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.status_live),
                                style = MaterialTheme.typography.labelSmall,
                                color = LiveCrimson
                            )
                        }
                    }
                }
            }

            if (onDeleteCustom != null && station.isCustom) {
                IconButton(
                    onClick = onDeleteCustom,
                    modifier = Modifier.testTag("delete_station_${station.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MutedStone,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_button_${station.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                    ),
                    tint = if (isFavorite) BroadcastAmber else WarmSilver,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
