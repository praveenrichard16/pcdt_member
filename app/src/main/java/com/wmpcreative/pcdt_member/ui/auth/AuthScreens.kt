package com.wmpcreative.pcdt_member.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.AuthRepository
import kotlinx.coroutines.launch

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("PCDT", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Member app — Mobile OTP")
        Spacer(Modifier.height(20.dp))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (signup && !otpStep) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
            label = { Text("Mobile") },
            prefix = { Text("+91 ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            enabled = !otpStep,
        )

        if (otpStep) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it.filter(Char::isDigit) },
                label = { Text("OTP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            demoOtp?.let {
                Spacer(Modifier.height(4.dp))
                Text("Demo OTP: $it", color = MaterialTheme.colorScheme.secondary)
            }
        }

        Spacer(Modifier.height(16.dp))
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
                        error = e.message
                    } finally {
                        busy = false
                    }
                }
            },
            enabled = !busy && phone.length == 10 && (!otpStep || otp.isNotBlank()) && (!signup || otpStep || name.isNotBlank()),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.height(20.dp), strokeWidth = 2.dp)
            else Text(if (otpStep) "Verify & sign in" else if (signup) "Create account" else "Send OTP")
        }

        TextButton(
            onClick = {
                signup = !signup
                otpStep = false
                error = null
                demoOtp = null
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(if (signup) "Already registered? Login" else "New here? Create account")
        }

        if (otpStep) {
            OutlinedButton(onClick = { otpStep = false; otp = ""; demoOtp = null }) {
                Text("Change number")
            }
        }
    }
}
