package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.MutedStone
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite
import com.example.util.EmailNameExtractor

@Composable
fun EmailSignUpScreen(
    onRegister: (email: String, displayName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var hasEditedName by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val extractedName = remember(email) { EmailNameExtractor.extractFirstName(email) }
    val effectiveName = if (hasEditedName) customName else extractedName

    val errEmailMsg = stringResource(R.string.signup_error_email)
    val errNameMsg = stringResource(R.string.signup_error_name)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = StudioSurfaceHigh,
        unfocusedContainerColor = StudioSurface,
        focusedBorderColor = BroadcastAmber,
        unfocusedBorderColor = StudioBorder,
        focusedLabelColor = BroadcastAmber,
        unfocusedLabelColor = WarmSilver,
        focusedTextColor = WarmWhite,
        unfocusedTextColor = WarmWhite,
        cursorColor = BroadcastAmber
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(StudioSurface)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_studio_1797867457864),
                    contentDescription = stringResource(R.string.cd_hero_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianBg.copy(alpha = 0.25f),
                                1f to ObsidianBg.copy(alpha = 0.92f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .background(BroadcastAmberContainer, RoundedCornerShape(50.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(BroadcastAmber, CircleShape)
                        )
                        Text(
                            text = stringResource(R.string.signup_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = BroadcastAmberLight
                        )
                    }
                    Text(
                        text = stringResource(R.string.signup_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = WarmWhite
                    )
                }
            }

            Text(
                text = stringResource(R.string.signup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSilver,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                    if (!hasEditedName) {
                        nameError = null
                    }
                },
                label = { Text(stringResource(R.string.signup_email_label)) },
                placeholder = { Text(stringResource(R.string.signup_email_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        tint = BroadcastAmber
                    )
                },
                singleLine = true,
                isError = emailError != null,
                supportingText = emailError?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_email_input")
            )

            // Live detected name preview chip
            AnimatedVisibility(visible = extractedName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BroadcastAmberContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BroadcastAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.signup_name_preview, extractedName),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmWhite
                        )
                    }
                }
            }

            // Editable Name Input (pre-filled from email!)
            OutlinedTextField(
                value = effectiveName,
                onValueChange = {
                    hasEditedName = true
                    customName = it
                    nameError = null
                },
                label = { Text(stringResource(R.string.signup_name_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = BrassGold
                    )
                },
                singleLine = true,
                isError = nameError != null,
                supportingText = nameError?.let { msg -> { Text(msg) } },
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_name_input")
            )

            // Optional local password field (never persisted or transmitted)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.signup_password_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = WarmSilver
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = WarmSilver
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_password_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val trimmedEmail = email.trim()
                    val finalName = effectiveName.trim()
                    var valid = true
                    if (!EmailNameExtractor.isValidEmail(trimmedEmail)) {
                        emailError = errEmailMsg
                        valid = false
                    }
                    if (finalName.isBlank()) {
                        nameError = errNameMsg
                        valid = false
                    }
                    if (valid) {
                        onRegister(trimmedEmail, finalName)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BroadcastAmber,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("signup_submit_button")
            ) {
                Text(
                    text = stringResource(R.string.signup_submit),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.signup_demo_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedStone
                )
            }
        }
    }
}
