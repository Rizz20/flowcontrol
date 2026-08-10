package com.example.flowcontrol.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.flowcontrol.models.EmployeeDTO

@Composable
fun ConfirmSubmissionDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Submission", style = MaterialTheme.typography.headlineSmall) },
        text = { Text("Are you sure you want to submit this pellet? This action cannot be undone. All scanned items will be recorded.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("Submit")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Go Back") }
        }
    )
}

@Composable
fun CancelProcessDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cancel Process", style = MaterialTheme.typography.headlineSmall) },
        text = { Text("Are you sure you want to cancel? All scanning progress will be lost and the pellet lock will be released.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Yes, Cancel")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Continue Scanning") }
        }
    )
}

@Composable
fun PelletLockedDialog(message: String?, lockedBy: EmployeeDTO?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pellet Unavailable", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(message ?: "This pellet is currently being scanned by another employee.")
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
fun SubmissionSuccessDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submission Successful", style = MaterialTheme.typography.headlineSmall) },
        text = { Text("All items have been verified and the pellet has been submitted successfully.") },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("OK")
            }
        }
    )
}

@Composable
fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Error", style = MaterialTheme.typography.headlineSmall) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}
