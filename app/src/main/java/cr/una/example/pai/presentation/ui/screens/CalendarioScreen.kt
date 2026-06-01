package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.CalendarioViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: CalendarioViewModel = hiltViewModel()
) {
    val studyBlocks by viewModel.studyBlocks.collectAsState()
    val materiaNombres by viewModel.materiaNombres.collectAsState()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val currentLanguage = rememberCurrentLanguage()

    LaunchedEffect(Unit) {
        viewModel.loadStudyBlocks()
    }

    // fechas con bloques de estudio
    val studyDates = remember(studyBlocks) {
        studyBlocks.mapNotNull { block ->
            block.startTime?.substring(0, 10)?.let { LocalDate.parse(it) }
        }.toSet()
    }

    // usamos el contexto localizado solo para strings
    LocalizedContext(language = currentLanguage.value) { ctx ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2F2F2))
        ) {
            // ------- Header verde -------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = ctx.getString(R.string.calendar),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = ctx.getString(R.string.study_time_manager),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { navController.navigate("add_time") },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            width = 1.dp,
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Color.White, Color.White)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = ctx.getString(R.string.add), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ctx.getString(R.string.study_time), color = Color.White)
                    }
                }
            }

            // ------- Contenido principal -------
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = ctx.getString(R.string.calendar),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(12.dp))

                CalendarMiniView(
                    selectedDate = selectedDate,
                    currentMonth = currentMonth,
                    onDateSelected = { selectedDate = it },
                    onMonthChange = { currentMonth = it },
                    studyDates = studyDates,
                    // pasamos el contexto para los nombres de días
                    ctx = ctx
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = ctx.getString(R.string.scheduled_times),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val filteredBlocks = studyBlocks.filter {
                    it.startTime?.startsWith(selectedDate.toString()) == true
                }

                if (filteredBlocks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Text(ctx.getString(R.string.no_study_times_for_day))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        items(filteredBlocks.size) { index ->
                            val block = filteredBlocks[index]
                            val subjectName =
                                materiaNombres[block.subjectId] ?: ctx.getString(R.string.unknown_subject)
                            StudyBlockCard(
                                ctx = ctx,
                                subjectName = subjectName,
                                startTime = block.startTime ?: "",
                                endTime = block.endTime ?: "",
                                priority = block.priority ?: 0,
                                status = block.status ?: ctx.getString(R.string.unknown)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarMiniView(
    selectedDate: LocalDate,
    currentMonth: YearMonth,
    onDateSelected: (LocalDate) -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    studyDates: Set<LocalDate> = emptySet(),
    ctx: android.content.Context
) {
    val firstDayOfMonth = currentMonth.atDay(1)
    val daysInMonth = currentMonth.lengthOfMonth()
    val dayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", ctx.resources.configuration.locales[0])

    // etiquetas de días según idioma
    val dayLabels = if (ctx.resources.configuration.locales[0].language == "es") {
        listOf("D", "L", "M", "M", "J", "V", "S")
    } else {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEFF0F3), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Encabezado del mes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onMonthChange(currentMonth.minusMonths(1)) }) {
                Icon(Icons.Default.ArrowBackIosNew, contentDescription = ctx.getString(R.string.previous_month))
            }

            Text(
                text = currentMonth.format(formatter).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )

            IconButton(onClick = { onMonthChange(currentMonth.plusMonths(1)) }) {
                Icon(Icons.Default.ArrowForwardIos, contentDescription = ctx.getString(R.string.next_month))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Días de la semana
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF555555)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val rows = (dayOfWeek + daysInMonth + 6) / 7
        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0..6) {
                    val dayNumber = row * 7 + col - dayOfWeek + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = currentMonth.atDay(dayNumber)
                        val isSelected = date == selectedDate
                        val hasStudy = studyDates.contains(date)

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onDateSelected(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(
                                            if (isSelected) Color(0xFF2E7D32) else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        color = if (isSelected) Color.White else Color.Black,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                                if (hasStudy) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                Color(0xFF2E7D32),
                                                shape = RoundedCornerShape(50)
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun StudyBlockCard(
    ctx: android.content.Context,
    subjectName: String,
    startTime: String,
    endTime: String,
    priority: Int,
    status: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("📚 ${ctx.getString(R.string.subject_label)}: $subjectName", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("🕒 ${ctx.getString(R.string.start)}: $startTime")
            Text("🏁 ${ctx.getString(R.string.end)}: $endTime")
            Text("⭐ ${ctx.getString(R.string.priority)}: $priority")
            Text("📘 ${ctx.getString(R.string.status)}: $status")
        }
    }
}
