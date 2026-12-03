package com.example.tplaboratoryandroid.feature.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppTextField
import com.example.tplaboratoryandroid.core.designsystem.component.PrimaryButton
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xxl)
    ) {
        Text(
            text = "TP Laboratory",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TpColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        Text(
            text = "Selamat datang kembali",
            style = MaterialTheme.typography.displaySmall,
            color = TpColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        Text(
            text = "Masuk dengan email dan kata sandi Anda.",
            style = MaterialTheme.typography.bodyMedium,
            color = TpColors.TextSecondary
        )

        if (!uiState.generalError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Lg))
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = TpColors.ErrorContainer,
                borderColor = TpColors.Error,
                contentPadding = PaddingValues(TpSpacing.Md)
            ) {
                Text(
                    text = uiState.generalError,
                    style = MaterialTheme.typography.bodySmall,
                    color = TpColors.OnErrorContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(TpSpacing.Xxl))

        Column(modifier = Modifier.padding(horizontal = TpSpacing.Md)) {
            AppTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "email@example.com",
                errorMessage = uiState.emailError,
                enabled = !uiState.isSubmitting,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(TpSpacing.Xl))

            AppTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = "Kata sandi",
                placeholder = "Masukkan kata sandi",
                errorMessage = uiState.passwordError,
                enabled = !uiState.isSubmitting,
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onSubmit()
                    }
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                text = if (uiState.isSubmitting) "Memproses..." else "Masuk",
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                isLoading = uiState.isSubmitting,
                modifier = Modifier.widthIn(min = 160.dp)
            )

            Spacer(modifier = Modifier.height(TpSpacing.Md))

            SecondaryButton(
                text = "Batal",
                onClick = onCancel,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.widthIn(min = 160.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    TPLaboratoryTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onCancel = {},
            onLoginSuccess = {}
        )
    }
}
