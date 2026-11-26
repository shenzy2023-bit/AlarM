package com.efe.alarm.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import kotlinx.coroutines.delay

@Composable
internal fun EmergencyPinDialog(
    hasEmergencyPin: Boolean,
    pinLockoutUntilMs: Long,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
    pinFailedAttempts: Int = 0
) {
    val palette = LocalCoquettePalette.current
    val haptics = LocalHapticFeedback.current
    var pinInput by remember { mutableStateOf("") }
    var isInvalidPin by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val failedAttempts = pinFailedAttempts
    val lockoutRemainingSec = ((pinLockoutUntilMs - nowMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    val isLockedOut = lockoutRemainingSec > 0
    val showInvalidFeedback = isInvalidPin
    // Do not surface stale "5/5" attempts once the lockout window has elapsed.
    val displayAttempts = if (pinLockoutUntilMs > 0L && nowMs >= pinLockoutUntilMs) 0 else failedAttempts

    val borderColor by animateColorAsState(
        targetValue = if (showInvalidFeedback || isLockedOut) palette.danger else palette.borderActive,
        label = "pinBorder"
    )

    LaunchedEffect(pinLockoutUntilMs) {
        nowMs = System.currentTimeMillis()
        while (nowMs < pinLockoutUntilMs) {
            delay(500L)
            nowMs = System.currentTimeMillis()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LockReset,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Acil Kapatma İzni",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2
                )
            }
        },
        text = {
            if (!hasEmergencyPin) {
                Text(
                    text = "Acil durum PIN kodu henüz ayarlanmamış. Bu özelliği kullanmak için Profil sekmesinden bir PIN kodu belirleyebilirsin.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Alarmı görev çözmeden durdurmak için belirlediğin acil durum PIN kodunu gir.",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Body
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { next ->
                            if (next.length <= 8 && next.all { it.isDigit() }) {
                                pinInput = next
                                isInvalidPin = false
                            }
                        },
                        enabled = !isLockedOut && !isVerifying,
                        label = { Text("PIN Kodu") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = showInvalidFeedback || isLockedOut,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = borderColor,
                            unfocusedBorderColor = palette.borderSubtle,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isLockedOut) {
                        Text(
                            text = "Çok fazla hatalı deneme. ${lockoutRemainingSec} sn sonra tekrar dene.",
                            color = palette.danger,
                            style = StitchTextStyles.Caption
                        )
                    } else if (showInvalidFeedback) {
                        Text(
                            text = if (displayAttempts > 0) {
                                "PIN kodu hatalı (${displayAttempts}/5). Lütfen tekrar dene."
                            } else {
                                "PIN kodu hatalı. Lütfen tekrar dene."
                            },
                            color = palette.danger,
                            style = StitchTextStyles.Caption
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (hasEmergencyPin) {
                Button(
                    enabled = !isLockedOut && !isVerifying && pinInput.isNotBlank(),
                    onClick = {
                        isVerifying = true
                        onVerifyPin(pinInput) { matched ->
                            isVerifying = false
                            if (matched) {
                                isInvalidPin = false
                                onVerified()
                            } else {
                                // A wrong PIN is the riskiest input in the app: make it impossible to
                                // miss without looking at the screen.
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isInvalidPin = true
                                pinInput = ""
                            }
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.textInverse
                    )
                ) {
                    Text("Alarmı Kapat", style = StitchTextStyles.BodyBold)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.textInverse
                    )
                ) {
                    Text("Tamam", style = StitchTextStyles.BodyBold)
                }
            }
        },
        dismissButton = {
            if (hasEmergencyPin) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Vazgeç",
                        color = palette.textSecondary,
                        style = StitchTextStyles.BodyBold
                    )
                }
            }
        }
    )
}
