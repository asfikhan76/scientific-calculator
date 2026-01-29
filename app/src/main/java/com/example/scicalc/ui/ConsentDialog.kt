package com.example.scicalc.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ConsentDialog(onAgree: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = { Button(onClick = onAgree) { Text("I Agree") } },
        dismissButton = { Button(onClick = onCancel) { Text("Cancel") } },
        title = { Text("Allow AI explanations?") },
        text = { Text("AI explanations send sanitized expressions to a third-party AI provider. See privacy policy.") }
    )
}