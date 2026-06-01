package cr.una.example.pai.presentation.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.presentation.navigation.NavRoute
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.*
import cr.una.example.pai.presentation.viewmodel.ConfiguracionViewModel
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun ConfiguracionScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    onLogout: () -> Unit = {}
) {
    val viewModel: ConfiguracionViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val sessionState by viewModel.sessionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentLanguage = rememberCurrentLanguage()

    LaunchedEffect(uiState.logoutCompleted) {
        if (uiState.logoutCompleted) {
            onLogout()
            viewModel.consumeLogoutCompleted()
        }
    }

    LocalizedContext(language = currentLanguage.value) { localizedContext ->
        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FA))
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 24.dp)
            ) {
                // ---------- Perfil ----------
                item {
                    val userName = sessionState.user?.name
                    val userEmail = sessionState.user?.email
                    if (!userName.isNullOrBlank() || !userEmail.isNullOrBlank()) {
                        ProfileSummaryCard(name = userName.orEmpty(), email = userEmail.orEmpty())
                        Spacer(Modifier.height(16.dp))
                    }

                    Text(
                        text = localizedContext.getString(R.string.general),
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))

                    SettingsItem(
                        title = localizedContext.getString(R.string.language),
                        subtitle = if (currentLanguage.value == "en") "English" else "Español",
                        icon = Icons.Filled.Language,
                        onClick = {
                            coroutineScope.launch {
                                val newLang = if (currentLanguage.value == "en") "es" else "en"
                                currentLanguage.value = newLang
                                saveLanguageToDataStore(context, newLang)
                            }
                        }
                    )

                    SettingsItem(
                        title = localizedContext.getString(R.string.my_profile),
                        subtitle = localizedContext.getString(R.string.edit_personal_information),
                        icon = Icons.Filled.Person,
                        onClick = { navController.navigate(NavRoute.Profile.route) }
                    )

                    SettingsItem(
                        title = localizedContext.getString(R.string.contact_us),
                        subtitle = localizedContext.getString(R.string.send_feedback_or_help),
                        icon = Icons.Filled.Email
                    )
                }

                // ---------- Seguridad ----------
                item {
                    Text(
                        text = localizedContext.getString(R.string.security),
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))

                    SettingsItem(
                        title = localizedContext.getString(R.string.change_password),
                        icon = Icons.Filled.Lock,
                        onClick = { navController.navigate(NavRoute.ChangePassword.route) }
                    )

                    SettingsItem(
                        title = localizedContext.getString(R.string.privacy_policy),
                        icon = Icons.Filled.Policy
                    )
                }

                // ---------- Cerrar Sesión ----------
                item {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Button(
                            onClick = { viewModel.logout() },
                            enabled = !uiState.isLoggingOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.isLoggingOut) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Text(
                                    text = if (uiState.isLoggingOut)
                                        localizedContext.getString(R.string.logging_out)
                                    else
                                        localizedContext.getString(R.string.logout),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // ---------- Info ----------
                item {
                    Spacer(Modifier.height(32.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = localizedContext.getString(R.string.share_info_text),
                            fontSize = 13.sp,
                            color = Color(0xFF9CA3AF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSummaryCard(name: String, email: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = AppColors.textBlack)
            if (email.isNotBlank()) {
                Text(email, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
            }
        }
    }
}

@Composable
fun SettingsItem(title: String, subtitle: String? = null, icon: ImageVector, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(18.dp),
                color = AppColors.primaryGreen.copy(alpha = 0.1f)
            ) {
                Icon(icon, null, tint = AppColors.primaryGreen, modifier = Modifier.padding(8.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = AppColors.textBlack)
                subtitle?.let {
                    Text(it, fontSize = 13.sp, color = Color(0xFF6B7280))
                }
            }
        }
        Icon(Icons.Filled.KeyboardArrowRight, null, tint = Color(0xFF9CA3AF))
    }
}
