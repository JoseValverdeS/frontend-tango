package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import cr.una.example.pai.R
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.HomeViewModel
import cr.una.example.pai.presentation.viewmodel.AIViewModel
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenTask: (String) -> Unit = {},
    onSeeAllTasks: () -> Unit = {},
    onSeeAllSubjects: () -> Unit = {}
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val aiViewModel: AIViewModel = hiltViewModel()
    val currentLanguage = rememberCurrentLanguage()

    val homeDataResult by viewModel.homeData.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchHomeData()
        aiViewModel.fetchAdvice()
    }

    // datos de ejemplo (los de tu código original)
    val subjects = remember { demoSubjects() }
    val tasks = remember { demoTasks() }

    val sState = rememberLazyListState()
    val tState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Scaffold(
            topBar = { HomeTopBar(ctx) },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Color(0xFFF2F2F2))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // ---------- Materias ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        ctx.getString(R.string.subjects),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    TextButton(onClick = onSeeAllSubjects) {
                        Text(ctx.getString(R.string.see_all), color = Color(0xFF00C853))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { scope.launch { scrollByItem(sState, -1) } }) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                    }
                    LazyRow(
                        state = sState,
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        itemsIndexed(subjects) { _, s ->
                            SubjectCard(ctx, s)
                            Spacer(Modifier.width(12.dp))
                        }
                    }
                    IconButton(onClick = { scope.launch { scrollByItem(sState, +1) } }) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ---------- Tareas ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        ctx.getString(R.string.tasks),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    TextButton(onClick = onSeeAllTasks) {
                        Text(ctx.getString(R.string.see_all), color = Color(0xFF00C853))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { scope.launch { scrollByItem(tState, -1) } }) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                    }
                    LazyRow(
                        state = tState,
                        modifier = Modifier
                            .weight(1f)
                            .height(120.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        itemsIndexed(tasks) { _, t ->
                            TaskCard(ctx, t, onOpenTask)
                            Spacer(Modifier.width(12.dp))
                        }
                    }
                    IconButton(onClick = { scope.launch { scrollByItem(tState, +1) } }) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ---------- Asistente IA ----------
                AIAssistantCard(ctx, aiViewModel)
            }
        }
    }
}

// ---------- Barra superior ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(ctx: android.content.Context) {
    TopAppBar(
        title = {
            Text(
                ctx.getString(R.string.home),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF00C853)
        )
    )
}

// ---------- Función scroll ----------
private suspend fun scrollByItem(state: LazyListState, delta: Int) {
    val idx = state.firstVisibleItemIndex + delta
    val target = idx.coerceAtLeast(0)
    state.animateScrollToItem(target)
}

// ---------- Datos y tarjetas ----------
private data class SubjectItem(val name: String, val duration: String, val start: String, val end: String)
private data class TaskItem(val id: Int, val title: String, val due: LocalDateTime)

@Composable
private fun SubjectCard(ctx: android.content.Context, s: SubjectItem) {
    ElevatedCard(
        modifier = Modifier
            .width(220.dp)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text("${ctx.getString(R.string.duration_label)} ${s.duration}", fontSize = 13.sp)
            Text("${ctx.getString(R.string.start_label)} ${s.start}", fontSize = 13.sp)
            Text("${ctx.getString(R.string.end_label)} ${s.end}", fontSize = 13.sp)
        }
    }
}

@Composable
private fun TaskCard(
    ctx: android.content.Context,
    t: TaskItem,
    onOpen: (String) -> Unit
) {
    val remain = remember(t.due) {
        val d = Duration.between(LocalDateTime.now(), t.due)
        val days = d.toDays()
        val hours = d.minusDays(days).toHours()
        "${days}d ${hours}h"
    }

    ElevatedCard(
        onClick = { onOpen(t.id.toString()) },
        modifier = Modifier
            .width(220.dp)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF212121))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(t.title, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("${ctx.getString(R.string.due_in)} $remain", color = Color(0xFFE0E0E0))
        }
    }
}

// ---------- Asistente IA (Conectado al backend) ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AIAssistantCard(
    ctx: android.content.Context,
    aiViewModel: AIViewModel
) {
    val adviceResult by aiViewModel.advice.collectAsState()
    val loading by aiViewModel.loading.collectAsState()
    val error by aiViewModel.error.collectAsState()

    var showCustomMessageDialog by remember { mutableStateOf(false) }
    var customMessage by remember { mutableStateOf("") }

    val advice = adviceResult?.getOrNull()

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFF00C853),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            ctx.getString(R.string.ai_assistant_home),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                        Text(
                            ctx.getString(R.string.personalized_tips),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF666666)
                        )
                    }
                }

                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFF00C853),
                        strokeWidth = 2.dp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Contenedor con scroll para el mensaje
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp, max = 200.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val currentError = error
                when {
                    currentError != null -> {
                        ErrorMessage(ctx, currentError)
                    }
                    advice != null -> {
                        val isBackendError =
                            advice.advice.contains("Error:", ignoreCase = true) ||
                                    advice.advice.contains("401 Unauthorized", ignoreCase = true) ||
                                    advice.advice.contains("Lo siento, no pude generar", ignoreCase = true)

                        if (isBackendError) {
                            ConfigurationRequiredMessage(ctx)
                        } else {
                            FormattedAdviceMessage(ctx, advice.advice, advice.customMessage)
                        }
                    }
                    else -> {
                        WelcomeMessage(ctx)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { aiViewModel.generateAdvice() },
                    modifier = Modifier.weight(1f),
                    enabled = !loading,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF00C853)
                    )
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(ctx.getString(R.string.generate), fontSize = 13.sp)
                }

                Button(
                    onClick = { showCustomMessageDialog = true },
                    modifier = Modifier.weight(1f),
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00C853)
                    )
                ) {
                    Icon(
                        Icons.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(ctx.getString(R.string.consult), fontSize = 13.sp)
                }
            }
        }
    }

    // Dialog para mensaje personalizado
    if (showCustomMessageDialog) {
        AlertDialog(
            onDismissRequest = { showCustomMessageDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Send,
                        contentDescription = null,
                        tint = Color(0xFF00C853),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(ctx.getString(R.string.custom_query_title))
                }
            },
            text = {
                Column {
                    Text(
                        ctx.getString(R.string.custom_query_body),
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { Text(ctx.getString(R.string.your_message)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        placeholder = { Text(ctx.getString(R.string.custom_message_placeholder_home)) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customMessage.isNotBlank()) {
                            aiViewModel.generateAdvice(customMessage.trim())
                            showCustomMessageDialog = false
                            customMessage = ""
                        }
                    },
                    enabled = customMessage.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Text(ctx.getString(R.string.generate))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCustomMessageDialog = false
                    customMessage = ""
                }) {
                    Text(ctx.getString(R.string.cancel), color = Color(0xFF666666))
                }
            }
        )
    }
}

// Componente para mensaje formateado de la IA
@Composable
private fun FormattedAdviceMessage(
    ctx: android.content.Context,
    advice: String,
    customMessage: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F9F4), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        val formattedText = formatAIAdvice(advice)

        formattedText.forEach { line ->
            when {
                line.startsWith("##") -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = line.removePrefix("##").trim(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00C853)
                    )
                    Spacer(Modifier.height(4.dp))
                }
                line.matches(Regex("^\\d+\\..*")) -> {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "●",
                            color = Color(0xFF00C853),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = line.replaceFirst(Regex("^\\d+\\.\\s*"), ""),
                            fontSize = 14.sp,
                            color = Color(0xFF333333),
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                line.startsWith("- ") || line.startsWith("• ") -> {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "▸",
                            color = Color(0xFF00C853),
                            fontSize = 14.sp
                        )
                        Text(
                            text = line.removePrefix("- ").removePrefix("• ").trim(),
                            fontSize = 14.sp,
                            color = Color(0xFF333333),
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                line.isNotBlank() -> {
                    Text(
                        text = line,
                        fontSize = 14.sp,
                        color = Color(0xFF333333),
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        if (customMessage != null) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFBDBDBD), thickness = 0.5.dp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF9E6), shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "💬",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ctx.getString(R.string.your_query),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF666666)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = customMessage,
                        fontSize = 13.sp,
                        color = Color(0xFF333333),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

private fun formatAIAdvice(advice: String): List<String> =
    advice.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

@Composable
private fun ErrorMessage(ctx: android.content.Context, error: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFEBEE), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "⚠️",
            fontSize = 20.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Column {
            Text(
                text = ctx.getString(R.string.ai_error_title),
                fontSize = 14.sp,
                color = Color(0xFFD32F2F),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = ctx.getString(R.string.ai_error_body),
                fontSize = 12.sp,
                color = Color(0xFF666666),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ConfigurationRequiredMessage(ctx: android.content.Context) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF3E0), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = "⚙️",
                fontSize = 20.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Column {
                Text(
                    text = ctx.getString(R.string.ai_config_required),
                    fontSize = 14.sp,
                    color = Color(0xFFFF6F00),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ctx.getString(R.string.ai_config_body),
                    fontSize = 12.sp,
                    color = Color(0xFF666666),
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFBDBDBD), thickness = 0.5.dp)
        Spacer(Modifier.height(8.dp))

        Text(
            text = ctx.getString(R.string.temp_tip_heading),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF00C853)
        )
        Spacer(Modifier.height(4.dp))

        val tempAdvice = listOf(
            "Organiza tus tareas por prioridad y fecha de vencimiento",
            "Dedica 25 minutos de estudio seguidos de 5 minutos de descanso (Pomodoro)",
            "Divide proyectos grandes en tareas más pequeñas y manejables",
            "Establece un horario fijo de estudio diario"
        )

        tempAdvice.forEach { tip ->
            Row(
                modifier = Modifier.padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "▸",
                    color = Color(0xFF00C853),
                    fontSize = 12.sp
                )
                Text(
                    text = tip,
                    fontSize = 12.sp,
                    color = Color(0xFF333333),
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WelcomeMessage(ctx: android.content.Context) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5), shape = RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "👋",
            fontSize = 24.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Column {
            Text(
                text = ctx.getString(R.string.welcome_hello),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B5E20)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = ctx.getString(R.string.welcome_text),
                fontSize = 13.sp,
                color = Color(0xFF666666),
                lineHeight = 18.sp
            )
        }
    }
}

// ---------- Datos de ejemplo ----------
private fun demoSubjects() = listOf(
    SubjectItem("Estructuras", "2H 00M", "Lun, 29 10:00", "Dic, 29 12:00"),
    SubjectItem("Cálculo", "1H 30M", "Mar, 10 09:00", "Dic, 10 10:30"),
    SubjectItem("Programación", "2H 00M", "Mié, 30 14:00", "Dic, 30 16:00"),
)

private fun demoTasks() = listOf(
    TaskItem(1, "Tarea de investigación", LocalDateTime.now().plusDays(5)),
    TaskItem(2, "Ensayo de lectura", LocalDateTime.now().plusDays(2).plusHours(12)),
    TaskItem(3, "Proyecto grupal", LocalDateTime.now().plusDays(10).plusMinutes(30)),
)
