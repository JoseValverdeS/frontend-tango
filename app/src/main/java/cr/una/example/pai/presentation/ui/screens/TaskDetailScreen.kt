package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.domain.model.Task
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val viewModel: TaskViewModel = hiltViewModel()
    val tasksResult by viewModel.tasks.collectAsState()
    val selectedTaskResult by viewModel.selectedTask.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.error.collectAsState()
    val currentLanguage = rememberCurrentLanguage()

    LaunchedEffect(taskId) {
        if (taskId.isNotBlank()) {
            viewModel.fetchTask(taskId)
        }
    }

    val cachedTask = tasksResult?.getOrNull()?.firstOrNull { it.id == taskId }
    val task = selectedTaskResult?.getOrNull() ?: cachedTask

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(ctx.getString(R.string.task_detail), color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = ctx.getString(R.string.back),
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.primaryGreen)
                )
            },
            modifier = modifier
        ) { innerPadding ->
            when {
                loading -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ctx.getString(R.string.error_prefix, errorMessage ?: ""),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                task != null -> {
                    TaskDetailContent(
                        ctx = ctx,
                        task = task,
                        modifier = Modifier.padding(innerPadding),
                        navController = navController
                    )
                }

                else -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ctx.getString(R.string.no_task_info_found))
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskDetailContent(
    ctx: android.content.Context,
    task: Task,
    modifier: Modifier = Modifier,
    navController: NavController
) {
    val viewModel: TaskViewModel = hiltViewModel()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = task.title.ifBlank { ctx.getString(R.string.task_without_title) },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Color(0xFF1F2937)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusChip(ctx, task.status ?: ctx.getString(R.string.pending))
            PriorityChip(ctx, task.priorityLabel ?: task.priority?.toString() ?: "1")
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F4EA)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.CalendarMonth,
                    contentDescription = ctx.getString(R.string.due_date),
                    tint = AppColors.primaryGreen,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        ctx.getString(R.string.due_date),
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                    Text(
                        text = task.dueDate ?: ctx.getString(R.string.no_date),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.primaryGreen
                    )
                }
            }
        }

        if (!task.description.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ctx.getString(R.string.description),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B7280)
                    )
                    Text(
                        text = task.description!!,
                        fontSize = 16.sp,
                        color = Color(0xFF111827)
                    )
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.PendingActions,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = ctx.getString(R.string.task_without_description),
                    color = Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            }
        }

        Button(
            onClick = { viewModel.toggleTaskStatus(task) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (task.status.equals("COMPLETED", true))
                    Color(0xFFF87171) else AppColors.primaryGreen
            )
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (task.status.equals("COMPLETED", true))
                    ctx.getString(R.string.mark_as_pending)
                else
                    ctx.getString(R.string.mark_as_completed),
                color = Color.White
            )
        }

        OutlinedButton(
            onClick = { showDeleteDialog = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
        ) {
            Text(ctx.getString(R.string.delete_task), color = Color.Red)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(task.id)
                    showDeleteDialog = false
                    navController.popBackStack()
                }) {
                    Text(ctx.getString(R.string.delete), color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(ctx.getString(R.string.cancel))
                }
            },
            title = { Text(ctx.getString(R.string.delete_task)) },
            text = { Text(ctx.getString(R.string.delete_task_confirmation)) }
        )
    }
}

@Composable
fun StatusChip(ctx: android.content.Context, status: String) {
    val (color, bg) = when (status.lowercase()) {
        "completed", "completada" -> Color(0xFF16A34A) to Color(0xFFD1FAE5)
        "in_progress", "en progreso" -> Color(0xFFF59E0B) to Color(0xFFFFF7E0)
        else -> Color(0xFF2563EB) to Color(0xFFE0E7FF)
    }
    Surface(color = bg, shape = CircleShape) {
        Text(
            text = status.replace("_", " ").replaceFirstChar { it.uppercase() },
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PriorityChip(ctx: android.content.Context, priority: String) {
    val (color, bg) = when (priority) {
        "1", ctx.getString(R.string.low) -> Color(0xFF10B981) to Color(0xFFD1FAE5)
        "2", ctx.getString(R.string.medium) -> Color(0xFFF59E0B) to Color(0xFFFFF7E0)
        "3", ctx.getString(R.string.high), "4", "5" -> Color(0xFFEF4444) to Color(0xFFFEE2E2)
        else -> Color(0xFF3B82F6) to Color(0xFFE0E7FF)
    }
    Surface(color = bg, shape = CircleShape) {
        Text(
            text = ctx.getString(R.string.priority_with_value, priority),
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
