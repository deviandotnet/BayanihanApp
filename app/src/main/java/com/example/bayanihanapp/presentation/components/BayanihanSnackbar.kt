package com.example.bayanihanapp.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bayanihanapp.ui.theme.ErrorRed
import com.example.bayanihanapp.ui.theme.SuccessGreen

/**
 * Custom snackbar that matches the Bayanihan app theme.
 *
 * To use different types of snackbars (Success, Error, Info), pass the type
 * as the "actionLabel" parameter when calling snackbarHostState.showSnackbar().
 * e.g., snackbarHostState.showSnackbar(message = "Done!", actionLabel = "Success")
 */
@Composable
fun BayanihanSnackbar(snackbarData: SnackbarData) {
    val isError = snackbarData.visuals.actionLabel == "Error"
    val isSuccess = snackbarData.visuals.actionLabel == "Success"

    val containerColor = when {
        isError -> ErrorRed
        isSuccess -> SuccessGreen
        else -> Color.DarkGray
    }

    val icon = when {
        isError -> Icons.Default.Error
        isSuccess -> Icons.Default.CheckCircle
        else -> Icons.Default.Info
    }

    Snackbar(
        modifier = Modifier.padding(16.dp),
        containerColor = containerColor,
        contentColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = snackbarData.visuals.message,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f) // Push the close button to the end
            )
            IconButton(
                onClick = { snackbarData.dismiss() }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Snackbar",
                    tint = Color.White
                )
            }
        }
    }
}
