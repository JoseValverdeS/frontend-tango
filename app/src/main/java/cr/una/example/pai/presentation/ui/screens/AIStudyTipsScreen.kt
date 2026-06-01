package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.AIViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIStudyTipsScreen(
    navController: NavController? = null,
    viewModel: AIViewModel = hiltViewModel()
) {
    val currentLanguage = rememberCurrentLanguage()
    val adviceResult by viewModel.advice.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    var customMessage by remember { mutableStateOf("") }
    var showCustomMessageDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchAdvice()
    }

    val advice = adviceResult?.getOrNull()

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.primaryGreen)
        ) {
            Spacer(Modifier.height(8.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    ctx.getString(R.string.ai_assistant),
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    ctx.getString(R.string.personalized_study_tips),
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.generateAdvice() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                        enabled = !loading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(ctx.getString(R.string.generate_new))
                    }

                    OutlinedButton(
                        onClick = { showCustomMessageDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                        enabled = !loading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(ctx.getString(R.string.customize))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                when {
                    loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AppColors.primaryGreen)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    ctx.getString(R.string.generating_personalized_tips),
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                    error != null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = error ?: ctx.getString(R.string.unknown_error),
                                    color = Color.Red,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { viewModel.fetchAdvice() }) {
                                    Text(ctx.getString(R.string.retry))
                                }
                            }
                        }
                    }
                    advice != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = AppColors.primaryGreen.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            tint = AppColors.primaryGreen,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ctx.getString(R.string.personalized_tip),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppColors.primaryGreen
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = advice.advice,
                                                fontSize = 15.sp,
                                                color = AppColors.textBlack,
                                                lineHeight = 22.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (advice.customMessage != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = ctx.getString(R.string.your_query),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = advice.customMessage,
                                            fontSize = 13.sp,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }

                            if (advice.generatedAt != null) {
                                Text(
                                    text = ctx.getString(R.string.generated_at, advice.generatedAt),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = ctx.getString(R.string.no_tips_available),
                                    fontSize = 16.sp,
                                    color = Color(0xFF6B7280)
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.generateAdvice() },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.primaryGreen)
                                ) {
                                    Text(ctx.getString(R.string.generate_tip))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCustomMessageDialog) {
            AlertDialog(
                onDismissRequest = { showCustomMessageDialog = false },
                title = { Text(ctx.getString(R.string.custom_message)) },
                text = {
                    Column {
                        Text(
                            ctx.getString(R.string.write_your_query),
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customMessage,
                            onValueChange = { customMessage = it },
                            label = { Text(ctx.getString(R.string.your_message)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            placeholder = { Text(ctx.getString(R.string.custom_message_placeholder)) }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customMessage.isNotBlank()) {
                                viewModel.generateAdvice(customMessage.trim())
                                showCustomMessageDialog = false
                                customMessage = ""
                            }
                        },
                        enabled = customMessage.isNotBlank()
                    ) {
                        Text(ctx.getString(R.string.generate))
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showCustomMessageDialog = false
                        customMessage = ""
                    }) {
                        Text(ctx.getString(R.string.cancel))
                    }
                }
            )
        }
    }
}
