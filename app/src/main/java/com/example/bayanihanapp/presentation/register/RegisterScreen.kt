package com.example.bayanihanapp.presentation.register

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bayanihanapp.R
import com.example.bayanihanapp.ui.theme.GradientGreenEnd
import com.example.bayanihanapp.ui.theme.GradientGreenStart
import com.example.bayanihanapp.ui.theme.TextSecondary
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.domain.model.UserRole

/**
 * Stateless Register screen composable.
 * Receives state and action handler — no direct ViewModel dependency.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {


        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Role Selection
            var expanded by remember { mutableStateOf(false) }

            // Top bar with back arrow
//            TopAppBar(
//                title = { },
//                navigationIcon = {
//                    IconButton(onClick = onNavigateBack) {
//                        Icon(
//                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                            contentDescription = "Back"
//                        )
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = Color.Transparent
//                )
//            )


            Spacer(Modifier.height(80.dp))

            //logo
            Image(
                painter = painterResource(R.drawable.bayanihan_icon_cropped),
                contentDescription = "Bayanihan Logo",
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "Create Account",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(GradientGreenStart, GradientGreenEnd)
                    )
                )
            )

            Text(
                text = "Join the Bayanihan community",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(20.dp))

            // Form fields
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Full Name
                OutlinedTextField(
                    value = state.fullName,
                    onValueChange = { onAction(RegisterAction.UpdateFullName(it)) },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.fullNameError != null,
                    supportingText = state.fullNameError?.let { { Text(it) } },
                    leadingIcon = {
                        Icon(Icons.Outlined.Person, contentDescription = null)
                    }
                )

                // Email
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { onAction(RegisterAction.UpdateEmail(it)) },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.emailError != null,
                    supportingText = state.emailError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    leadingIcon = {
                        Icon(Icons.Outlined.Email, contentDescription = null)
                    }
                )

                // Password
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onAction(RegisterAction.UpdatePassword(it)) },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { { Text(it) } },
                    visualTransformation = if (state.isPasswordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(Icons.Outlined.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { onAction(RegisterAction.TogglePasswordVisibility) }) {
                            Icon(
                                imageVector = if (state.isPasswordVisible)
                                    Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    }
                )

                // Repeat Password
                OutlinedTextField(
                    value = state.repeatPassword,
                    onValueChange = { onAction(RegisterAction.UpdateRepeatPassword(it)) },
                    label = { Text("Confirm Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.repeatPasswordError != null,
                    supportingText = state.repeatPasswordError?.let { { Text(it) } },
                    visualTransformation = if (state.isRepeatPasswordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(Icons.Outlined.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { onAction(RegisterAction.ToggleRepeatPasswordVisibility) }) {
                            Icon(
                                imageVector = if (state.isRepeatPasswordVisible)
                                    Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "Toggle repeat password visibility"
                            )
                        }
                    }
                )

                // Phone Number
                OutlinedTextField(
                    value = state.phoneNumber,
                    onValueChange = { onAction(RegisterAction.UpdatePhoneNumber(it)) },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.phoneNumberError != null,
                    supportingText = state.phoneNumberError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingIcon = {
                        Icon(Icons.Outlined.Phone, contentDescription = null)
                    }
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = state.selectedRole.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Account Role") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(16.dp),
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        UserRole.entries.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.displayName) },
                                onClick = {
                                    onAction(RegisterAction.UpdateRole(role))
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Register Button
                Button(
                    onClick = { onAction(RegisterAction.Submit) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Register Account",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Navigate back to log in
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Already have an account? ",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Login",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { onNavigateBack() }
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    BayanihanAppTheme {
        RegisterScreen(
            state = RegisterState(),
            onAction = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Register - Validation Errors")
@Composable
fun RegisterScreenErrorPreview() {
    BayanihanAppTheme {
        RegisterScreen(
            state = RegisterState(
                fullName = "",
                email = "invalid-email",
                password = "123",
                repeatPassword = "456",
                phoneNumber = "09",
                fullNameError = "Full name is required",
                emailError = "Enter a valid email address",
                passwordError = "Password must be at least 6 characters",
                repeatPasswordError = "Passwords do not match",
                phoneNumberError = "Enter a valid phone number (at least 10 digits)"
            ),
            onAction = {},
            onNavigateBack = {}
        )
    }
}