package com.example.tripplan.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripplan.firebase.AuthManager
import com.example.tripplan.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onSignUpClick: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf("") }   // blue "good news" message
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        Text(
            text = "Welcome back! 👋",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter your email address and password to log in",
            fontSize = 16.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(32.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "Email address",
            icon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            icon = Icons.Filled.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // "Forgot Password?" on the right side
        Text(
            text = "Forgot Password?",
            color = OceanBlue,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.End)
                .clickable {
                    infoMessage = ""
                    if (email.isBlank()) {
                        errorMessage = "Type your email first, then press Forgot Password"
                    } else {
                        errorMessage = ""
                        AuthManager.resetPassword(
                            email = email.trim(),
                            onSuccess = { infoMessage = "Password reset email sent 📧" },
                            onError = { message -> errorMessage = message }
                        )
                    }
                }
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = errorMessage, color = ErrorRed, fontSize = 14.sp)
        }
        if (infoMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = infoMessage, color = OceanBlue, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(28.dp))

        AuthButton(
            text = "Log In",
            isLoading = isLoading,
            onClick = {
                infoMessage = ""
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Please enter your email and password"
                } else {
                    errorMessage = ""
                    isLoading = true
                    AuthManager.login(
                        email = email.trim(),
                        password = password,
                        onSuccess = {
                            isLoading = false
                            onLoginSuccess()
                        },
                        onError = { message ->
                            isLoading = false
                            errorMessage = message
                        }
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Don't have an account? ", color = TextGray)
            Text(
                text = "Sign Up",
                color = OceanBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onSignUpClick() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    TripPlanTheme {
        LoginScreen()
    }
}