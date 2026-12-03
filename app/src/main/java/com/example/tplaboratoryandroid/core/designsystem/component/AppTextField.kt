package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = if (isPassword) {
        KeyboardOptions(keyboardType = KeyboardType.Password)
    } else {
        KeyboardOptions.Default
    },
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val isError = !errorMessage.isNullOrBlank()

    val effectiveVisualTransformation = if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    val effectiveTrailingIcon: (@Composable () -> Unit)? = when {
        trailingIcon != null -> trailingIcon
        isPassword -> {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Sembunyikan kata sandi"
                        } else {
                            "Tampilkan kata sandi"
                        },
                        tint = TpColors.TextSecondary
                    )
                }
            }
        }
        else -> null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TpColors.TextPrimary,
                modifier = Modifier.padding(bottom = TpSpacing.Sm)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TpColors.TextPrimary),
            placeholder = placeholder?.let { hint ->
                {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TpColors.Placeholder
                    )
                }
            },
            leadingIcon = leadingIcon,
            trailingIcon = effectiveTrailingIcon,
            isError = isError,
            supportingText = errorMessage?.takeIf { it.isNotBlank() }?.let { message ->
                {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TpColors.Error
                    )
                }
            },
            visualTransformation = effectiveVisualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            shape = RoundedCornerShape(TpCornerRadius.Medium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TpColors.Background,
                unfocusedContainerColor = TpColors.Background,
                disabledContainerColor = TpColors.SurfaceCard,
                errorContainerColor = TpColors.Background,
                focusedBorderColor = TpColors.PrimaryBronze,
                unfocusedBorderColor = TpColors.Placeholder,
                disabledBorderColor = TpColors.Divider,
                errorBorderColor = TpColors.Error,
                cursorColor = TpColors.PrimaryBronze
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTextFieldPreview() {
    TPLaboratoryTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TpSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
        ) {
            AppTextField(
                value = "",
                onValueChange = {},
                label = "Email",
                placeholder = "email@example.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            AppTextField(
                value = "secret123",
                onValueChange = {},
                label = "Kata sandi",
                placeholder = "Masukkan kata sandi",
                isPassword = true
            )
            AppTextField(
                value = "invalid-email",
                onValueChange = {},
                label = "Email",
                errorMessage = "Format email tidak valid."
            )
        }
    }
}
