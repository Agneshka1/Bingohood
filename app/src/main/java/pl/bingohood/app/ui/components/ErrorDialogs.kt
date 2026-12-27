package pl.bingohood.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun InternetRequiredDialog(onExit: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Wystąpił błąd") },
        text = { Text("Połącz się z internetem i uruchom aplikację ponownie.") },
        confirmButton = {
            TextButton(onClick = onExit) { Text("Wyjdź z aplikacji") }
        }
    )
}

@Composable
fun ErrorDialog(
    message: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wystąpił błąd") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onRetry) { Text("Spróbuj ponownie") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Zamknij") }
        }
    )
}
