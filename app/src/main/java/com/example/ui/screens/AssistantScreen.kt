package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AssistantMessage
import com.example.data.ai.MessageSender
import com.example.model.RadioStation
import com.example.ui.components.StationArtwork
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssistantScreen(
    messages: List<AssistantMessage>,
    quickReplies: List<String>,
    isThinking: Boolean,
    showPlaceholderNotice: Boolean,
    bottomContentPadding: Dp,
    onSendMessage: (String) -> Unit,
    onRestart: () -> Unit,
    onPlayStation: (RadioStation) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isThinking) {
        val targetIndex = (messages.size + if (isThinking) 1 else 0).coerceAtLeast(1) - 1
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(bottom = bottomContentPadding)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(BroadcastAmberContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = BroadcastAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.assistant_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmWhite
                    )
                    Text(
                        text = stringResource(R.string.assistant_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onRestart,
                modifier = Modifier.testTag("assistant_restart_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.assistant_restart),
                    tint = WarmSilver
                )
            }
        }

        // Honest Firebase requirement banner when using placeholder assistant mode
        if (showPlaceholderNotice) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrassGoldContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.assistant_placeholder_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmWhite.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Conversation List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    onPlayStation = onPlayStation
                )
            }

            if (isThinking) {
                item(key = "thinking") {
                    Row(
                        modifier = Modifier
                            .background(StudioSurface, RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = BroadcastAmber,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Düşünüyorum…",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSilver
                        )
                    }
                }
            }

            // Quick Reply Pills right below the latest assistant question
            if (!isThinking && quickReplies.isNotEmpty()) {
                item(key = "quick_replies") {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickReplies.forEach { reply ->
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = StudioSurfaceHigh,
                                border = BorderStroke(1.dp, BroadcastAmber.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { onSendMessage(reply) }
                                    .testTag("assistant_quick_reply")
                            ) {
                                Text(
                                    text = reply,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BroadcastAmberLight,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.assistant_input_placeholder),
                        color = WarmSilver
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurfaceHigh,
                    unfocusedContainerColor = StudioSurface,
                    focusedBorderColor = BroadcastAmber,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = WarmWhite,
                    unfocusedTextColor = WarmWhite,
                    cursorColor = BroadcastAmber
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("assistant_message_input")
            )

            IconButton(
                onClick = {
                    val trimmed = inputText.trim()
                    if (trimmed.isNotEmpty() && !isThinking) {
                        inputText = ""
                        onSendMessage(trimmed)
                    }
                },
                enabled = inputText.isNotBlank() && !isThinking,
                modifier = Modifier.testTag("assistant_send_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (inputText.isNotBlank() && !isThinking) BroadcastAmber else StudioSurfaceHigh,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.assistant_send),
                        tint = if (inputText.isNotBlank() && !isThinking) ObsidianBg else WarmSilver,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: AssistantMessage,
    onPlayStation: (RadioStation) -> Unit
) {
    val isUser = message.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = when {
                isUser -> BroadcastAmber
                message.isError -> com.example.ui.theme.LiveCrimson.copy(alpha = 0.16f)
                else -> StudioSurface
            },
            border = when {
                isUser -> null
                message.isError -> BorderStroke(1.dp, com.example.ui.theme.LiveCrimson.copy(alpha = 0.65f))
                else -> BorderStroke(1.dp, StudioBorder.copy(alpha = 0.7f))
            },
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isUser) ObsidianBg else WarmWhite,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        // Inline Live Recommended Station Card
        val station = message.suggestedStation
        if (station != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BroadcastAmberContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, BroadcastAmber.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .testTag("assistant_recommended_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.assistant_recommended_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StationArtwork(
                            station = station,
                            size = 56.dp,
                            cornerRadius = 14.dp,
                            isActive = true
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${station.primaryGenre} • ${station.dialFrequencyLabel} MHz • ${station.technicalBadge}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!message.suggestionReason.isNullOrBlank()) {
                        Text(
                            text = message.suggestionReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmWhite.copy(alpha = 0.85f)
                        )
                    }
                    Button(
                        onClick = { onPlayStation(station) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BroadcastAmber,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assistant_listen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.assistant_listen_now))
                    }
                }
            }
        }
    }
}
