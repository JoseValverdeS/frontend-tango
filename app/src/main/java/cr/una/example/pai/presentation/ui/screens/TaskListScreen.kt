package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
fun TaskListScreen(
    navController: NavController,
    onOpenTask: (String) -> Unit,
    modifier: Modifier = Modifier,
    userIdOverride: String? = null
) {
    val vm: TaskViewModel = hiltViewModel()
    val tasksResult by vm.tasks.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val currentUserId by vm.currentUserId.collectAsState()
    val currentLanguage = rememberCurrentLanguage()

    LaunchedEffect(userIdOverride, currentUserId) {
        val targetUserId = userIdOverride?.takeIf { it.isNotBlank() } ?: currentUserId
        vm.fetchTasks(targetUserId)
    }

    val tasks = tasksResult?.getOrNull().orEmpty()

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(AppColors.primaryGreen)
        ) {
            Spacer(Modifier.height(8.dp))

            // Encabezado
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    ctx.getString(R.string.task_label),
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    ctx.getString(R.string.task_manager),
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { navController.navigate("add_task") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(ctx.getString(R.string.add_task), modifier = Modifier.padding(start = 4.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Barra de búsqueda
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.primaryGreen)
                    .padding(horizontal = 20.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = ctx.getString(R.string.search_for_tasks),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when {
                        loading -> {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                        }

                        !error.isNullOrBlank() -> {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = ctx.getString(R.string.error_prefix, error ?: ""),
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = vm::retry) {
                                        Text(ctx.getString(R.string.retry))
                                    }
                                }
                            }
                        }

                        tasks.isEmpty() -> {
                            item { EmptyTasksCard(ctx) }
                        }

                        else -> {
                            itemsIndexed(
                                tasks,
                                key = { index, task ->
                                    task.id.takeIf { it.isNotBlank() }
                                        ?: "task-$index-${task.hashCode()}"
                                }
                            ) { _, task ->
                                TaskCardSimple(ctx, task, onOpenTask)
                            }
                        }
                    }

                    item { Spacer(Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
fun TaskCardSimple(
    ctx: android.content.Context,
    task: Task,
    onOpenTask: (String) -> Unit
) {
    val hasValidId = task.id.isNotBlank()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .let { base -> if (hasValidId) base.clickable { onOpenTask(task.id) } else base },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = ctx.getString(R.string.due_prefix, task.dueDate ?: ctx.getString(R.string.no_date)),
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = task.title.ifBlank { ctx.getString(R.string.task_without_name) },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.textBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            task.description?.takeIf { it.isNotBlank() }?.let { description ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = AppColors.primaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = " ${(task.status ?: ctx.getString(R.string.no_status)).replace('_', ' ')}",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE0F2E9)
                ) {
                    Text(
                        text = task.priorityLabel ?: task.priority?.toString() ?: "-",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.primaryGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyTasksCard(ctx: android.content.Context) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = ctx.getString(R.string.no_tasks_registered),
                fontSize = 16.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}
