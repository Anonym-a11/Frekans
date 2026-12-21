package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@Composable
fun AddStationDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, url: String, genre: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var urlError by remember { mutableStateOf<String?>(null) }

    val errNameMsg = stringResource(R.string.error_station_name)
    val errUrlMsg = stringResource(R.string.error_stream_url)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BroadcastAmber,
        unfocusedBorderColor = StudioBorder,
        focusedLabelColor = BroadcastAmber,
        unfocusedLabelColor = WarmSilver,
        focusedTextColor = WarmWhite,
        unfocusedTextColor = WarmWhite,
        cursorColor = BroadcastAmber
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        titleContentColor = WarmWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_add_station_title),
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text(stringResource(R.string.label_station_name)) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_station_name_input")
                )

                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        urlError = null
                    },
                    label = { Text(stringResource(R.string.label_stream_url)) },
                    placeholder = { Text(stringResource(R.string.placeholder_stream_url)) },
                    singleLine = true,
                    isError = urlError != null,
                    supportingText = urlError?.let { msg -> { Text(msg) } },
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_station_url_input")
                )

                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text(stringResource(R.string.label_station_genre)) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_station_genre_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = WarmSilver)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedUrl = url.trim()
                    var valid = true
                    if (trimmedName.isBlank()) {
                        nameError = errNameMsg
                        valid = false
                    }
                    if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
                        urlError = errUrlMsg
                        valid = false
                    }
                    if (valid) {
                        onAdd(trimmedName, trimmedUrl, genre.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BroadcastAmber,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("save_custom_station_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    )
}
