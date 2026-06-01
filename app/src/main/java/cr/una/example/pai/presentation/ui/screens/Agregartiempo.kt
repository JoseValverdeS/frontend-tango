package cr.una.example.pai.presentation.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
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
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.ui.components.BottomBar
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.AddAvailableTimeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAvailableTimeScreen(
    onBack: () -> Unit = {},
    navController: NavController,
    userRole: UserRole
) {
    val scroll = rememberScrollState()
    val baseContext = LocalContext.current                  // contexto real
    val currentLanguage = rememberCurrentLanguage()
    val viewModel: AddAvailableTimeViewModel = hiltViewModel()
    val currentUserId by viewModel.currentUserId.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedSubjectLabel by remember { mutableStateOf<String?>(null) }
    var priority by remember { mutableStateOf<Int?>(null) }

    var startDateTime by remember { mutableStateOf("") }
    var endDateTime by remember { mutableStateOf("") }

    var expandedSubject by remember { mutableStateOf(false) }
    var expandedPriority by remember { mutableStateOf(false) }

    val priorities = (1..5).toList()
    val sdfDisplay = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

    // cargar materias del user
    LaunchedEffect(currentUserId) {
        if (!currentUserId.isNullOrBlank()) {
            viewModel.loadSubjects(currentUserId)
        }
    }

    // contexto localizado para strings
    LocalizedContext(language = currentLanguage.value) { ctx ->

        // función que abre date + time usando contexto real
        fun pickDateTime(onDateSelected: (String) -> Unit) {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                baseContext,
                { _, year, month, day ->
                    TimePickerDialog(
                        baseContext,
                        { _, hour, minute ->
                            calendar.set(year, month, day, hour, minute)
                            onDateSelected(isoFormat.format(calendar.time))
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(ctx.getString(R.string.add_study_time_title)) },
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
                // ▼ Materia
                ExposedDropdownMenuBox(
                    expanded = expandedSubject,
                    onExpandedChange = { expandedSubject = !expandedSubject }
                ) {
                    OutlinedTextField(
                        value = selectedSubjectLabel ?: ctx.getString(R.string.select_subject),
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
                                    text = { Text(subj.name) },
                                    onClick = {
                                        selectedSubjectId = subj.id
                                        selectedSubjectLabel = subj.name
                                        expandedSubject = false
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

                // ▼ Fecha/hora inicio
                OutlinedTextField(
                    value = if (startDateTime.isNotBlank()) {
                        sdfDisplay.format(isoFormat.parse(startDateTime)!!)
                    } else "",
                    onValueChange = {},
                    label = { Text(ctx.getString(R.string.start)) },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { pickDateTime { startDateTime = it } }) {
                            Icon(
                                Icons.Filled.AccessTime,
                                contentDescription = ctx.getString(R.string.select_date_time)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // ▼ Fecha/hora fin
                OutlinedTextField(
                    value = if (endDateTime.isNotBlank()) {
                        sdfDisplay.format(isoFormat.parse(endDateTime)!!)
                    } else "",
                    onValueChange = {},
                    label = { Text(ctx.getString(R.string.end)) },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { pickDateTime { endDateTime = it } }) {
                            Icon(
                                Icons.Filled.AccessTime,
                                contentDescription = ctx.getString(R.string.select_date_time)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (selectedSubjectId.isNullOrBlank() ||
                            startDateTime.isBlank() ||
                            endDateTime.isBlank()
                        ) {
                            Toast.makeText(
                                baseContext,
                                ctx.getString(R.string.fill_required_fields),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        viewModel.createStudyBlock(
                            subjectId = selectedSubjectId!!,
                            startTime = startDateTime,
                            endTime = endDateTime,
                            priority = priority ?: 1
                        ) {
                            Toast.makeText(
                                baseContext,
                                ctx.getString(R.string.study_time_saved),
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(ctx.getString(R.string.save))
                }
            }
        }
    }
}
