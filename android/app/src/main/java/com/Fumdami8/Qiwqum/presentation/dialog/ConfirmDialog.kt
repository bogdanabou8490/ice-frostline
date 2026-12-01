package com.Fumdami8.Qiwqum.presentation.dialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.theme.AlertRust
import com.Fumdami8.Qiwqum.core.theme.DeepHarbor
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.theme.SnowWhite

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        shape = RoundedCornerShape(24.dp),
        containerColor = SnowWhite,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DeepHarbor
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.cta_reset),
                    style = MaterialTheme.typography.labelLarge,
                    color = AlertRust
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.cta_keep),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMuted
                )
            }
        }
    )
}
