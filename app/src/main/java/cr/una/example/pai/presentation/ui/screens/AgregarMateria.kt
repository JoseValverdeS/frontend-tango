package cr.una.example.pai.presentation.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.domain.model.Subject
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.ui.components.BottomBar
import cr.una.example.pai.presentation.viewmodel.SubjectViewModel
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.ui.state.SubjectFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectScreen(
    onBack: () -> Unit = {},
    onSave: (SubjectFormState) -> Unit = {}, // lo mantenemos
    navController: NavController,
    userRole: UserRole,
    viewModel: SubjectViewModel = hiltViewModel()
) {
    val scroll = rememberScrollState()
    val baseContext = LocalContext.current          // 👈 ESTE es el contexto real (el de la Activity)
    val currentLanguage = rememberCurrentLanguage()

    var title by remember { mutableStateOf("") }
    var selectedPeriodId by remember { mutableStateOf<String?>(null) }
    var selectedPeriodName by remember { mutableStateOf<String?>(null) }
    var hours by remember { mutableStateOf<Int?>(null) }
    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var professor by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var expandedPeriod by remember { mutableStateOf(false) }
    var expandedHours by remember { mutableStateOf(false) }

    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val periods by viewModel.periods.collectAsState()

    val hoursOptions = (1..20).toList()
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val isoSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    LaunchedEffect(Unit) {
        viewModel.fetchPeriods()
    }

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(baseContext, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // usamos el contexto localizado SOLO para las cadenas
    LocalizedContext(language = currentLanguage.value) { ctx ->

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = ctx.getString(R.string.add_subject),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    },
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
            bottomBar = {
                BottomBar(navController = navController, userRole = userRole)
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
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
                        label = { Text(ctx.getString(R.string.subject_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    )

                    // --------- Períodos ----------
                    ExposedDropdownMenuBox(
                        expanded = expandedPeriod,
                        onExpandedChange = { expandedPeriod = !expandedPeriod && !loading }
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = selectedPeriodName ?: ctx.getString(R.string.select_period),
                            onValueChange = { },
                            label = { Text(ctx.getString(R.string.period)) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPeriod)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !loading && periods.isNotEmpty()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedPeriod,
                            onDismissRequest = { expandedPeriod = false }
                        ) {
                            if (periods.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(ctx.getString(R.string.no_periods_available)) },
                                    onClick = { expandedPeriod = false },
                                    enabled = false
                                )
                            } else {
                                periods.forEach { period ->
                                    DropdownMenuItem(
                                        text = { Text(period.name) },
                                        onClick = {
                                            selectedPeriodId = period.id
                                            selectedPeriodName = period.name
                                            expandedPeriod = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // --------- Horas ----------
                    ExposedDropdownMenuBox(
                        expanded = expandedHours,
                        onExpandedChange = { expandedHours = !expandedHours && !loading }
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = hours?.toString() ?: ctx.getString(R.string.hours),
                            onValueChange = { },
                            label = { Text(ctx.getString(R.string.hours_per_week)) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHours)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !loading
                        )
                        ExposedDropdownMenu(
                            expanded = expandedHours,
                            onDismissRequest = { expandedHours = false }
                        ) {
                            hoursOptions.forEach { h ->
                                DropdownMenuItem(
                                    text = { Text(h.toString()) },
                                    onClick = {
                                        hours = h
                                        expandedHours = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = professor,
                        onValueChange = { professor = it },
                        label = { Text(ctx.getString(R.string.professor)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    )

                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text(ctx.getString(R.string.code)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    )

                    // aquí pasamos ctx para el label, pero baseContext para el diálogo
                    DateField(
                        label = ctx.getString(R.string.start_date),
                        date = startDate,
                        onDateSelected = { startDate = it },
                        displayContext = ctx,
                        dialogContext = baseContext,
                        sdf = sdf,
                        enabled = !loading
                    )

                    DateField(
                        label = ctx.getString(R.string.end_date),
                        date = endDate,
                        onDateSelected = { endDate = it },
                        displayContext = ctx,
                        dialogContext = baseContext,
                        sdf = sdf,
                        enabled = !loading
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (title.isBlank() ||
                                selectedPeriodId == null ||
                                hours == null ||
                                startDate == null ||
                                endDate == null
                            ) {
                                Toast.makeText(
                                    baseContext,
                                    ctx.getString(R.string.fill_required_fields),
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }

                            val subject = Subject(
                                name = title.trim(),
                                code = code.trim().takeIf { it.isNotEmpty() },
                                professor = professor.trim().takeIf { it.isNotEmpty() },
                                weeklyHours = hours,
                                startDate = isoSdf.format(startDate!!),
                                endDate = isoSdf.format(endDate!!),
                                userId = "",
                                periodId = selectedPeriodId!!
                            )

                            viewModel.createSubject(subject)
                            Toast.makeText(
                                baseContext,
                                ctx.getString(R.string.saving_subject),
                                Toast.LENGTH_SHORT
                            ).show()
                            onBack()
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = !loading
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(ctx.getString(R.string.save))
                        }
                    }
                }

                if (loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun DateField(
    label: String,
    date: Date?,
    onDateSelected: (Date) -> Unit,
    displayContext: Context,   // para los strings traducidos
    dialogContext: Context,    // para crear el DatePickerDialog (Activity real)
    sdf: SimpleDateFormat,
    enabled: Boolean = true
) {
    val display = date?.let { sdf.format(it) } ?: ""
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    OutlinedTextField(
        value = display,
        onValueChange = { },
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(
                onClick = {
                    if (enabled) {
                        DatePickerDialog(
                            dialogContext,   // 👈 aquí usamos el contexto de la Activity
                            { _, y, m, d ->
                                val cal = Calendar.getInstance()
                                cal.set(y, m, d, 0, 0, 0)
                                onDateSelected(cal.time)
                            },
                            year,
                            month,
                            day
                        ).show()
                    }
                },
                enabled = enabled
            ) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = displayContext.getString(R.string.select_date)
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled
    )
}
