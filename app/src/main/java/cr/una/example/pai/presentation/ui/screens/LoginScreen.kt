package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cr.una.example.pai.R
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.LoginUiState
import cr.una.example.pai.presentation.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val currentLanguage = rememberCurrentLanguage()

    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            onLoginSuccess()
            viewModel.onNavigated()
        }
    }

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Surface {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoginHeader(ctx)

                Spacer(modifier = Modifier.height(24.dp))

                LoginForm(
                    ctx = ctx,
                    state = uiState,
                    onEmailChanged = viewModel::onEmailChanged,
                    onPasswordChanged = viewModel::onPasswordChanged,
                    onSubmit = {
                        focusManager.clearFocus()
                        viewModel.onSubmit()
                    },
                    onGoToRegister = onGoToRegister
                )
            }
        }
    }
}

@Composable
private fun LoginHeader(ctx: android.content.Context) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = ctx.getString(R.string.app_logo),
        modifier = Modifier
            .size(200.dp)
            .padding(bottom = 12.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = ctx.getString(R.string.welcome_back),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )

    Text(
        text = ctx.getString(R.string.login_to_continue),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LoginForm(
    ctx: android.content.Context,
    state: LoginUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoToRegister: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        EmailField(ctx = ctx, state = state, onEmailChanged = onEmailChanged)
        PasswordField(ctx = ctx, state = state, onPasswordChanged = onPasswordChanged, onSubmit = onSubmit)

        if (!state.backendError.isNullOrBlank()) {
            Text(
                text = state.backendError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }

        LoginButton(ctx = ctx, state = state, onSubmit = onSubmit)

        TextButton(onClick = onGoToRegister) {
            Text(text = ctx.getString(R.string.create_account))
        }

        Text(
            text = ctx.getString(R.string.app_footer),
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmailField(
    ctx: android.content.Context,
    state: LoginUiState,
    onEmailChanged: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = ctx.getString(R.string.email), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.showEmailError && state.emailError != null,
            supportingText = {
                if (state.showEmailError && state.emailError != null) {
                    Text(
                        text = state.emailError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )
    }
}

@Composable
private fun PasswordField(
    ctx: android.content.Context,
    state: LoginUiState,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = ctx.getString(R.string.password), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChanged,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.showPasswordError && state.passwordError != null,
            supportingText = {
                if (state.showPasswordError && state.passwordError != null) {
                    Text(
                        text = state.passwordError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() })
        )
    }
}

@Composable
private fun LoginButton(ctx: android.content.Context, state: LoginUiState, onSubmit: () -> Unit) {
    Button(
        onClick = onSubmit,
        enabled = state.isFormValid && !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White
        )
    ) {
        if (state.isLoading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Text(text = ctx.getString(R.string.logging_in), fontSize = 16.sp)
            }
        } else {
            Text(text = ctx.getString(R.string.login), fontSize = 16.sp)
        }
    }
}
