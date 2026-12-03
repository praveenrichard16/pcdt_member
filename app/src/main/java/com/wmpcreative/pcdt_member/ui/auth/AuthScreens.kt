package com.wmpcreative.pcdt_member.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.R
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.AuthRepository
import com.wmpcreative.pcdt_member.ui.theme.PcdtBlue
import com.wmpcreative.pcdt_member.ui.theme.PcdtBlueDark
import com.wmpcreative.pcdt_member.ui.theme.PcdtBlueSoft
import com.wmpcreative.pcdt_member.ui.theme.PcdtCanvas
import com.wmpcreative.pcdt_member.ui.theme.PcdtGreen
import com.wmpcreative.pcdt_member.ui.theme.PcdtInk
import com.wmpcreative.pcdt_member.ui.theme.PcdtLine
import com.wmpcreative.pcdt_member.ui.theme.PcdtMuted
import com.wmpcreative.pcdt_member.ui.theme.PcdtOrange
import kotlinx.coroutines.launch

private val FieldShape = RoundedCornerShape(16.dp)
private val CardShape = RoundedCornerShape(28.dp)

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onAuthenticated: (UserDto) -> Unit,
) {
    var signup by remember { mutableStateOf(false) }
    var otpStep by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var demoOtp by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF071A2E),
                        Color(0xFF0A3A6E),
                        Color(0xFF0F6BB5),
                        PcdtCanvas,
                    ),
                    startY = 0f,
                    endY = 1400f,
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 28.dp, y = 72.dp)
                .size(160.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-36).dp, y = 180.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(PcdtGreen.copy(alpha = 0.12f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(28.dp))
            Image(
                painter = painterResource(R.drawable.pcdt_logo_full),
                contentDescription = "PCDT NGO",
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(84.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Member portal",
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(28.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                color = Color.White,
                shadowElevation = 10.dp,
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                ) {
                    AuthModeSwitch(
                        signup = signup,
                        enabled = !otpStep && !busy,
                        onChange = {
                            signup = it
                            otpStep = false
                            error = null
                            demoOtp = null
                            otp = ""
                        },
                    )

                    Spacer(Modifier.height(22.dp))

                    AnimatedContent(
                        targetState = Triple(signup, otpStep, demoOtp),
                        transitionSpec = {
                            (fadeIn() + slideInVertically { it / 8 }) togetherWith
                                (fadeOut() + slideOutVertically { -it / 10 })
                        },
                        label = "auth-step",
                    ) { (isSignup, isOtp, demo) ->
                        Column {
                            Text(
                                text = when {
                                    isOtp -> "Enter verification code"
                                    isSignup -> "Create your account"
                                    else -> "Welcome back"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = PcdtInk,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = when {
                                    isOtp -> "We sent a 6-digit OTP to +91 $phone"
                                    isSignup -> "Join PCDT savings & welfare loans with your mobile number"
                                    else -> "Sign in securely with a one-time password"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = PcdtMuted,
                            )
                            Spacer(Modifier.height(20.dp))

                            error?.let {
                                Surface(
                                    color = Color(0xFFFFF1F0),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = it,
                                        color = Color(0xFFB42318),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                            }

                            if (isSignup && !isOtp) {
                                AuthField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Full name",
                                    leading = Icons.Outlined.Person,
                                )
                                Spacer(Modifier.height(12.dp))
                                AuthField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = "Email (optional)",
                                    leading = Icons.Outlined.Email,
                                    keyboardType = KeyboardType.Email,
                                )
                                Spacer(Modifier.height(12.dp))
                            }

                            AuthField(
                                value = phone,
                                onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                                label = "Mobile number",
                                leading = Icons.Outlined.PhoneAndroid,
                                prefix = "+91 ",
                                keyboardType = KeyboardType.Phone,
                                enabled = !isOtp,
                            )

                            if (isOtp) {
                                Spacer(Modifier.height(12.dp))
                                AuthField(
                                    value = otp,
                                    onValueChange = { otp = it.filter(Char::isDigit).take(6) },
                                    label = "OTP code",
                                    leading = Icons.Outlined.Lock,
                                    keyboardType = KeyboardType.NumberPassword,
                                )
                                demo?.let {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        color = PcdtBlueSoft,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "Demo OTP: $it",
                                            color = PcdtBlueDark,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                busy = true
                                error = null
                                try {
                                    if (!otpStep) {
                                        val data = if (signup) {
                                            authRepository.signup(name.trim(), phone, email.trim().ifBlank { null })
                                        } else {
                                            authRepository.sendOtp(phone)
                                        }
                                        demoOtp = data.demoOtp
                                        otpStep = true
                                    } else {
                                        val user = authRepository.verifyOtp(phone, otp)
                                        onAuthenticated(user)
                                    }
                                } catch (e: ApiException) {
                                    error = e.message
                                } catch (e: Exception) {
                                    error = e.message ?: "Something went wrong"
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy &&
                            phone.length == 10 &&
                            (!otpStep || otp.length >= 4) &&
                            (!signup || otpStep || name.isNotBlank()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PcdtBlue,
                            contentColor = Color.White,
                            disabledContainerColor = PcdtBlue.copy(alpha = 0.35f),
                            disabledContentColor = Color.White.copy(alpha = 0.8f),
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = Color.White,
                            )
                        } else {
                            Text(
                                text = when {
                                    otpStep -> "Verify & continue"
                                    signup -> "Create account"
                                    else -> "Send OTP"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    if (otpStep) {
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                otpStep = false
                                otp = ""
                                demoOtp = null
                                error = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Change mobile number", color = PcdtBlue)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Secure OTP login · Savings · Loans · Documents",
                color = PcdtMuted,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PcdtGreen),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Women savings & welfare loans",
                    color = PcdtMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PcdtOrange),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuthModeSwitch(
    signup: Boolean,
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PcdtBlueSoft)
            .padding(4.dp),
    ) {
        AuthModeChip(
            label = "Login",
            selected = !signup,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            onClick = { onChange(false) },
        )
        AuthModeChip(
            label = "Sign up",
            selected = signup,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            onClick = { onChange(true) },
        )
    }
}

@Composable
private fun AuthModeChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) PcdtBlue else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else PcdtBlueDark,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leading: androidx.compose.ui.graphics.vector.ImageVector,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        prefix = prefix?.let { { Text(it, color = PcdtMuted) } },
        leadingIcon = {
            Icon(leading, contentDescription = null, tint = PcdtBlue)
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = FieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PcdtBlue,
            unfocusedBorderColor = PcdtLine,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color(0xFFF7FAFD),
            disabledContainerColor = Color(0xFFF0F5FA),
            focusedLabelColor = PcdtBlue,
            cursorColor = PcdtBlue,
        ),
    )
}
