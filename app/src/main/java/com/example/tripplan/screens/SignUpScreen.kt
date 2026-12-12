package com.example.tripplan.screens

import android.util.Patterns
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripplan.firebase.AuthManager
import com.example.tripplan.ui.theme.*

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit = {},   // what to do after the account is created
    onLoginClick: () -> Unit = {}       // what to do when "Log In" is pressed
) {
    // STATE: what the user typed + messages
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()     // don't go under the clock / bottom bar
            .imePadding()            // move up when the keyboard opens
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(text = "🌊", fontSize = 52.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Create Account",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = OceanBlue
        )
        Text(
            text = "Sign up to get started",
            fontSize = 16.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(32.dp))

        AuthTextField(
            value = username,
            onValueChange = { username = it },
            placeholder = "Username",
            icon = Icons.Filled.Person
        )
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "Enter your email",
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
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Confirm Password",
            icon = Icons.Filled.Lock,
            isPassword = true
        )

        // Show the error only if there is one
        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = ErrorRed,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        AuthButton(
            text = "Sign Up",
            isLoading = isLoading,
            onClick = {
                // 1) Check the input BEFORE sending it to Firebase
                errorMessage = when {
                    username.isBlank() || email.isBlank() ||
                            password.isBlank() || confirmPassword.isBlank() ->
                        "Please fill in all fields"
                    !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                        "Please enter a valid email"
                    password.length < 6 ->
                        "Password must be at least 6 characters"
                    password != confirmPassword ->
                        "Passwords do not match"
                    else -> ""
                }

                // 2) If everything is OK -> create the account
                if (errorMessage.isEmpty()) {
                    isLoading = true
                    AuthManager.signUp(
                        username = username.trim(),
                        email = email.trim(),
                        password = password,
                        onSuccess = {
                            isLoading = false
                            onSignUpSuccess()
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

        Row {
            Text(text = "Already have an account? ", color = TextGray)
            Text(
                text = "Log In",
                color = OceanBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    TripPlanTheme {
        SignUpScreen()
    }
}