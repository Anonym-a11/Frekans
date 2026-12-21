package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettings
import com.example.model.BrowseRegion
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onToggleHighQuality: (Boolean) -> Unit,
    onSelectRegion: (BrowseRegion) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        titleContentColor = WarmWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.setting_high_quality),
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmWhite
                        )
                        Text(
                            text = stringResource(R.string.setting_high_quality_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSilver
                        )
                    }
                    Switch(
                        checked = settings.highQualityOnly,
                        onCheckedChange = onToggleHighQuality,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = BroadcastAmber,
                            uncheckedThumbColor = WarmSilver,
                            uncheckedTrackColor = StudioSurfaceHigh
                        ),
                        modifier = Modifier.testTag("setting_high_quality_switch")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.setting_country_default),
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrowseRegion.entries.forEach { region ->
                            FilterChip(
                                selected = settings.defaultRegion == region,
                                onClick = { onSelectRegion(region) },
                                label = { Text(region.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BroadcastAmberContainer,
                                    selectedLabelColor = BroadcastAmberLight,
                                    containerColor = StudioSurfaceHigh,
                                    labelColor = WarmSilver
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = settings.defaultRegion == region,
                                    borderColor = StudioBorder,
                                    selectedBorderColor = BroadcastAmber
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = StudioBorder)

                if (settings.isRegistered) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.account_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmWhite
                        )
                        Text(
                            text = stringResource(
                                R.string.account_signed_in_as,
                                settings.userName,
                                settings.userEmail
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSilver
                        )
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("settings_sign_out_button")
                        ) {
                            Text(
                                text = stringResource(R.string.account_sign_out),
                                color = BroadcastAmber
                            )
                        }
                    }
                    HorizontalDivider(color = StudioBorder)
                }

                Column {
                    Text(
                        text = stringResource(R.string.setting_about_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.setting_about_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSilver
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BroadcastAmber,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.action_done))
            }
        }
    )
}
