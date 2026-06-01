package cr.una.example.pai.presentation.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.domain.model.Task
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.ui.components.BottomBar
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onBack: () -> Unit = {},
    navController: NavController,
    userRole: UserRole
) {
    val scroll = rememberScrollState()
    val baseContext = LocalContext.current          // 👈 contexto real para el DatePicker
    val currentLanguage = rememberCurrentLanguage()
    val viewModel: TaskViewModel = hiltViewModel()
    val currentUserId by viewModel.currentUserId.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var title by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf<Date?>(null) }
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedSubjectLabel by remember { mutableStateOf("Seleccione materia") }
    var priority by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }

    var expandedSubject by remember { mutableStateOf(false) }
    var expandedPriority by remember { mutableStateOf(false) }

    val priorities = (1..5).toList()
    val sdfDisplay = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // Cargar materias del usuario al entrar
    LaunchedEffect(currentUserId) {
        if (!currentUserId.isNullOrBlank()) {
            viewModel.loadSubjects(currentUserId)
        }
    }

    // contexto localizado SOLO para strings
    LocalizedContext(language = currentLanguage.value) { ctx ->

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(ctx.getString(R.string.add_task)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = ctx.getString(R.string.back)
                            )
                        }
                    }
                )
            },
            bottomBar = { BottomBar(navController = navController, userRole = userRole) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(scroll)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(ctx.getString(R.string.task_title)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                // ▼ Materia (desde backend)
                ExposedDropdownMenuBox(
                    expanded = expandedSubject,
                    onExpandedChange = { expandedSubject = !expandedSubject }
                ) {
                    OutlinedTextField(
                        value = selectedSubjectLabel,
                        onValueChange = {},
                        label = { Text(ctx.getString(R.string.subject_label)) },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSubject)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        supportingText = {
                            if (subjects.isEmpty()) {
                                Text(
                                    ctx.getString(R.string.no_subjects_available_go_to_subjects),
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("${subjects.size} ${ctx.getString(R.string.subjects_available_suffix)}")
                            }
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSubject,
                        onDismissRequest = { expandedSubject = false }
                    ) {
                        if (subjects.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text(ctx.getString(R.string.no_subjects_available)) },
                                onClick = { },
                                enabled = false
                            )
                        } else {
                            subjects.forEach { subj ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(subj.name)
                                            Text(
                                                text = ctx.getString(R.string.id_short, subj.id.take(8)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedSubjectId = subj.id
                                        selectedSubjectLabel = subj.name
                                        expandedSubject = false
                                        android.util.Log.d(
                                            "AgregarTarea",
                                            "Materia seleccionada: ${subj.name}, ID: ${subj.id}"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // ▼ Prioridad
                ExposedDropdownMenuBox(
                    expanded = expandedPriority,
                    onExpandedChange = { expandedPriority = !expandedPriority }
                ) {
                    OutlinedTextField(
                        value = priority?.toString() ?: ctx.getString(R.string.select_priority_1_5),
                        onValueChange = {},
                        label = { Text(ctx.getString(R.string.priority)) },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPriority)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPriority,
                        onDismissRequest = { expandedPriority = false }
                    ) {
                        priorities.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.toString()) },
                                onClick = {
                                    priority = option
                                    expandedPriority = false
                                }
                            )
                        }
                    }
                }

                // ▼ Fecha
                val calendar = remember { Calendar.getInstance() }
                val dateText = remember { mutableStateOf("") }

                OutlinedTextField(
                    value = dateText.value,
                    onValueChange = {},
                    label = { Text(ctx.getString(R.string.due_date)) },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            DatePickerDialog(
                                baseContext,                         // 👈 contexto real
                                { _, year, month, day ->
                                    calendar.set(year, month, day)
                                    dueDate = calendar.time
                                    dateText.value = sdfDisplay.format(calendar.time)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) {
                            Icon(
                                Icons.Filled.CalendarMonth,
                                contentDescription = ctx.getString(R.string.select_date)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // ▼ Descripción
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(ctx.getString(R.string.description_note)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                )

                Button(
                    onClick = {
                        val uid = currentUserId.orEmpty()
                        val sid = selectedSubjectId.orEmpty()

                        if (title.isBlank() || sid.isBlank() || priority == null) {
                            Toast.makeText(
                                baseContext,
                                ctx.getString(R.string.fill_required_fields),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        val displayDate = dueDate?.let { sdfDisplay.format(it) } // dd/MM/yyyy

                        val newTask = Task(
                            id = "",
                            userId = uid,
                            subjectId = sid,
                            title = title.trim(),
                            description = note.trim().ifBlank { null },
                            priority = priority ?: 1,
                            dueDate = displayDate,
                            status = "PENDING"
                        )

                        viewModel.addTask(newTask)
                        Toast.makeText(
                            baseContext,
                            ctx.getString(R.string.task_saved_success),
                            Toast.LENGTH_SHORT
                        ).show()
                        navController.popBackStack()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(ctx.getString(R.string.save))
                }
            }
        }
    }
}
