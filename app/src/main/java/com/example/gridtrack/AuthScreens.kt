
package com.example.gridtrack

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }

    val context = LocalContext.current
    val credentialStore = remember {
        CredentialStore(context.applicationContext)
    }

    val savedCredentials = remember {
        credentialStore.load()
    }

    var email by remember {
        mutableStateOf(savedCredentials?.first ?: "")
    }

    var password by remember {
        mutableStateOf(savedCredentials?.second ?: "")
    }

    var rememberCredentials by remember {
        mutableStateOf(savedCredentials != null)
    }

    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    // Translated error messages
    val emptyFieldsError = stringResource(R.string.auth_enter_both)
    val loginFailedError = stringResource(R.string.auth_login_failed)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.auth_login_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = Color.Black
            )
        )

        Spacer(Modifier.height(10.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = Color.Black
            )
        )

        Spacer(Modifier.height(10.dp))

        // Remember Credentials
        Row {
            Text(stringResource(R.string.remember))

            Spacer(Modifier.width(10.dp))

            Switch(
                checked = rememberCredentials,
                onCheckedChange = {
                    rememberCredentials = it

                    if (!it) {
                        credentialStore.clear()
                    }
                }
            )
        }

        Spacer(Modifier.height(10.dp))

        if (error.isNotEmpty()) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Login button
        Button(
            enabled = !loading,
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = emptyFieldsError
                } else {
                    loading = true
                    error = ""

                    auth.signInWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->
                        loading = false

                        if (task.isSuccessful) {

                            if (rememberCredentials) {
                                credentialStore.save(
                                    email.trim(),
                                    password
                                )
                            } else {
                                credentialStore.clear()
                            }

                            onLoginSuccess()

                        } else {
                            error = task.exception?.localizedMessage
                                ?: loginFailedError
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (loading) {
                    stringResource(R.string.loading)
                } else {
                    stringResource(R.string.login)
                }
            )
        }

        TextButton(
            onClick = onSignUpClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.auth_no_account))
        }
    }
}

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    // Translated messages
    val fillFieldsError = stringResource(R.string.auth_fill_fields)
    val passwordsError = stringResource(R.string.auth_passwords_mismatch)
    val shortPasswordError = stringResource(R.string.auth_short_password)
    val signupFailedError = stringResource(R.string.auth_signup_failed)
    val tryAgainError = stringResource(R.string.auth_try_again)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.auth_signup_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = Color.Black
            )
        )

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = Color.Black
            )
        )

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = {
                Text(stringResource(R.string.confirm_password))
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = Color.Black
            )
        )

        Spacer(Modifier.height(10.dp))

        if (error.isNotEmpty()) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Create Account button
        Button(
            enabled = !loading,
            onClick = {
                when {
                    email.isBlank() ||
                            password.isBlank() ||
                            confirmPassword.isBlank() -> {
                        error = fillFieldsError
                    }

                    password != confirmPassword -> {
                        error = passwordsError
                    }

                    password.length < 6 -> {
                        error = shortPasswordError
                    }

                    else -> {
                        loading = true
                        error = ""

                        auth.createUserWithEmailAndPassword(
                            email.trim(),
                            password
                        ).addOnCompleteListener { task ->
                            loading = false

                            if (task.isSuccessful) {
                                onSignUpSuccess()
                            } else {
                                error = signupFailedError + " " +
                                        (task.exception?.localizedMessage
                                            ?: tryAgainError)
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (loading) {
                    stringResource(R.string.loading)
                } else {
                    stringResource(R.string.create_account)
                }
            )
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.back_login))
        }
    }
}
