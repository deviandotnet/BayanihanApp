package com.example.bayanihanapp.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bayanihanapp.R
import com.example.bayanihanapp.presentation.login.LoginAction
import com.example.bayanihanapp.presentation.login.LoginState
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.ui.theme.GradientGreenEnd
import com.example.bayanihanapp.ui.theme.GradientGreenStart
import com.example.bayanihanapp.ui.theme.TextSecondary


@Composable
fun LoginScreen(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    onNavigateToRegister: () -> Unit = {},
) {

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.White))
    {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Box(modifier = Modifier
                .fillMaxWidth()
                .padding(top = 34.dp),
                contentAlignment = Alignment.Center)
            {
                Image(
                    painter = painterResource(R.drawable.bayanihan_icon_cropped),
                    contentDescription = "Background Image",
                    modifier = Modifier
                        .size(105.dp)
                        .offset(y = 10.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Text(
                text = "Bayanihan",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 4.sp,
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GradientGreenStart,
                            GradientGreenEnd
                        )
                    )
                )
            )

            Text(
                text = "PANTRY",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = GradientGreenEnd,
                letterSpacing = 1.sp
            )

            Text(
                text = "Save food. Share hope",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GradientGreenEnd
            )
            
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {

                OutlinedTextField(
                    value = state.email,
                    onValueChange = { onAction(LoginAction.UpdateEmail(it)) },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.emailError != null,
                    supportingText = state.emailError?.let { { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Person Icon"
                        )
                    }
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onAction(LoginAction.UpdatePassword(it)) },
                    label = { Text("Password") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { { Text(it) } },
                    visualTransformation = if (state.isPasswordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Lock Icon"
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { onAction(LoginAction.TogglePasswordVisibility) }) {
                            Icon(
                                imageVector = if (state.isPasswordVisible)
                                    Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    }
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,

                    ) {
                        IconToggleButton(
                            checked = state.rememberMe,
                            onCheckedChange = { onAction(LoginAction.ToggleRememberMe(it)) }
                        ) {
                            Icon(
                                imageVector =
                                    if (state.rememberMe)
                                        Icons.Default.CheckBox
                                    else
                                        Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null
                            )
                        }

                        Text(
                            text = "Remember me",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "Forgot password?",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary),
                    enabled = !state.isLoading,
                    onClick = { onAction(LoginAction.Submit) }
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Login",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "or continue with",
                style = TextStyle(
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize
                )
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.background),
                    onClick = {
                    }
                ) {
                    Text(
                        text = "Continue as Guest",
                        color = MaterialTheme.colorScheme.onBackground
                    )

                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    ),
                    onClick = onNavigateToRegister
                ) {
                    Text(
                        text = "Create Account",
                        color = MaterialTheme.colorScheme.primary
                    )

                }

            }

            Spacer(Modifier.weight(1f))

            Image(
                painter = painterResource(R.drawable.bayanihan_veggies),
                contentDescription = "Background Image",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.offset(y = 15.dp),
            )

        }

    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview(){
    BayanihanAppTheme {
        LoginScreen(
            state = LoginState(),
            onAction = {},
            onNavigateToRegister = {}
        )
    }

}