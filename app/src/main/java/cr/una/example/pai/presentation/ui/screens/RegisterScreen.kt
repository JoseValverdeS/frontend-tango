package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cr.una.example.pai.R
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val viewModel: RegisterViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val currentLanguage = rememberCurrentLanguage()

    val showFullNameError = (uiState.showValidationErrors || uiState.fullName.isNotBlank()) && uiState.fullNameError != null
    val showEmailError = (uiState.showValidationErrors || uiState.email.isNotBlank()) && uiState.emailError != null
    val showDegreeError = (uiState.showValidationErrors || uiState.degree.isNotBlank()) && uiState.degreeError != null
    val showYearError = (uiState.showValidationErrors || uiState.yearOfStudy.isNotBlank()) && uiState.yearOfStudyError != null
    val showUniversityError = (uiState.showValidationErrors || uiState.university.isNotBlank()) && uiState.universityError != null
    val showPasswordError = (uiState.showValidationErrors || uiState.password.isNotBlank()) && uiState.passwordError != null
    val showConfirmPasswordError = (uiState.showValidationErrors || uiState.confirmPassword.isNotBlank()) && uiState.confirmPasswordError != null

    LaunchedEffect(uiState.signupSuccess) {
        if (uiState.signupSuccess) {
            onRegisterSuccess()
            viewModel.consumeSuccess()
        }
    }

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Scaffold(
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    uiState.backendError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.onSubmit() },
                        enabled = !uiState.isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(ctx.getString(R.string.create_account))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = onGoToLogin) {
                        Text(ctx.getString(R.string.already_have_account))
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                Text(ctx.getString(R.string.join_pai), style = MaterialTheme.typography.titleLarge)
                Text(
                    ctx.getString(R.string.create_account_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = uiState.fullName,
                    onValueChange = viewModel::onFullNameChanged,
                    label = { Text(ctx.getString(R.string.full_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showFullNameError,
                    supportingText = {
                        if (showFullNameError) {
                            Text(
                                uiState.fullNameError ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = { Text(ctx.getString(R.string.email)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showEmailError,
                    supportingText = {
                        if (showEmailError) {
                            Text(
                                uiState.emailError ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.degree,
                        onValueChange = viewModel::onDegreeChanged,
                        label = { Text(ctx.getString(R.string.degree)) },
                        modifier = Modifier.weight(1f),
                        isError = showDegreeError,
                        supportingText = {
                            if (showDegreeError) {
                                Text(
                                    uiState.degreeError ?: "",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                    OutlinedTextField(
                        value = uiState.yearOfStudy,
                        onValueChange = viewModel::onYearOfStudyChanged,
                        label = { Text(ctx.getString(R.string.year)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        isError = showYearError,
                        supportingText = {
                            if (showYearError) {
                                Text(
                                    uiState.yearOfStudyError ?: "",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                }
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.university,
                    onValueChange = viewModel::onUniversityChanged,
                    label = { Text(ctx.getString(R.string.university)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showUniversityError,
                    supportingText = {
                        if (showUniversityError) {
                            Text(
                                uiState.universityError ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChanged,
                    label = { Text(ctx.getString(R.string.password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showPasswordError,
                    supportingText = {
                        if (showPasswordError) {
                            Text(
                                uiState.passwordError ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChanged,
                    label = { Text(ctx.getString(R.string.confirm_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showConfirmPasswordError,
                    supportingText = {
                        if (showConfirmPasswordError) {
                            Text(
                                uiState.confirmPasswordError ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = uiState.acceptedTerms,
                        onCheckedChange = viewModel::onAcceptedTermsChanged
                    )
                    Text(
                        text = ctx.getString(R.string.accept_terms),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.showValidationErrors && uiState.acceptedTermsError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        uiState.acceptedTermsError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(100.dp))
            }
        }
    }
}
