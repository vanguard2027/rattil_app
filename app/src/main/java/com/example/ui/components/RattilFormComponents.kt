package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RattilDarkBackground
import com.example.ui.theme.RattilFieldBackground
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilSpacing
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.LocalTextStyle

@Composable
fun RattilPrimaryButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = RoundedCornerShape(999.dp),
  colors: ButtonColors = ButtonDefaults.buttonColors(
    containerColor = RattilGold,
    contentColor = RattilOnGold,
  ),
  contentPadding: PaddingValues = PaddingValues(horizontal = RattilSpacing.xl, vertical = RattilSpacing.sm),
  content: @Composable RowScope.() -> Unit,
) {
  Button(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = shape,
    colors = colors,
    contentPadding = contentPadding,
    content = content,
  )
}

@Composable
fun RattilSecondaryButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = MaterialTheme.shapes.medium,
  border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  contentPadding: PaddingValues = PaddingValues(horizontal = RattilSpacing.md, vertical = RattilSpacing.xs),
  content: @Composable RowScope.() -> Unit,
) {
  OutlinedButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = shape,
    border = border,
    contentPadding = contentPadding,
    content = content,
  )
}

@Composable
fun RattilTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  readOnly: Boolean = false,
  textStyle: TextStyle = LocalTextStyle.current,
  label: (@Composable () -> Unit)? = null,
  placeholder: (@Composable () -> Unit)? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  supportingText: (@Composable () -> Unit)? = null,
  shape: Shape = MaterialTheme.shapes.medium,
  isError: Boolean = false,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  singleLine: Boolean = false,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  minLines: Int = 1,
) {
  val fieldContainerColor = if (MaterialTheme.colorScheme.background == RattilDarkBackground) {
    MaterialTheme.colorScheme.surfaceVariant
  } else {
    RattilFieldBackground
  }
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    readOnly = readOnly,
    textStyle = textStyle,
    label = label,
    placeholder = placeholder,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    supportingText = supportingText,
    isError = isError,
    visualTransformation = visualTransformation,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    singleLine = singleLine,
    maxLines = maxLines,
    minLines = minLines,
    shape = shape,
    colors = OutlinedTextFieldDefaults.colors(
      focusedTextColor = MaterialTheme.colorScheme.onSurface,
      unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
      disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
      focusedContainerColor = fieldContainerColor,
      unfocusedContainerColor = fieldContainerColor,
      disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
      errorContainerColor = MaterialTheme.colorScheme.errorContainer,
      cursorColor = MaterialTheme.colorScheme.primary,
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
      errorBorderColor = MaterialTheme.colorScheme.error,
      focusedLabelColor = MaterialTheme.colorScheme.primary,
      unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ),
  )
}

@Composable
fun RattilConfirmationDialog(
  title: String,
  message: String,
  confirmLabel: String,
  dismissLabel: String = "إلغاء",
  destructive: Boolean = false,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      RattilPrimaryButton(
        onClick = onConfirm,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (destructive) MaterialTheme.colorScheme.error else RattilGold,
          contentColor = if (destructive) MaterialTheme.colorScheme.onError else RattilOnGold,
        ),
      ) {
        Text(confirmLabel, style = MaterialTheme.typography.labelLarge)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(dismissLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    },
  )
}
