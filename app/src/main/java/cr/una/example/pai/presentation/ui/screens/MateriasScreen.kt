package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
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
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateriasScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    viewModel: SubjectViewModel = hiltViewModel()
) {
    // 👇 esta es la misma forma que ya usas en ConfiguracionScreen
    val currentLanguage = rememberCurrentLanguage()

    // datos del viewmodel
    val subjectsResult by viewModel.subjects.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    // cargar materias al entrar
    LaunchedEffect(Unit) {
        viewModel.fetchSubjects()
    }

    val subjects = subjectsResult?.getOrNull() ?: emptyList()

    // 👇 todo lo de abajo ya se ejecuta con el contexto en el idioma elegido
    LocalizedContext(language = currentLanguage.value) { ctx ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.primaryGreen)
        ) {
            Spacer(Modifier.height(8.dp))

            // ---------- Encabezado ----------
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = ctx.getString(R.string.subjects_title), // "Materias"
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = ctx.getString(R.string.subjects_admin), // "Administrador de materias"
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))

                // Botón agregar materia
                OutlinedButton(
                    onClick = { navController?.navigate("add_subject") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(
                        text = ctx.getString(R.string.subject_button), // "Materia"
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ---------- Barra de búsqueda ----------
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
                            text = ctx.getString(R.string.search_subjects), // "Buscar materias"
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ---------- Lista blanca ----------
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
                            CircularProgressIndicator(color = AppColors.primaryGreen)
                        }
                    }

                    error != null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = error ?: ctx.getString(R.string.unknown_error),
                                    color = Color.Red,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { viewModel.fetchSubjects() }) {
                                    Text(ctx.getString(R.string.retry))
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (subjects.isEmpty()) {
                                item {
                                    EmptyMateriasCard(
                                        title = ctx.getString(R.string.empty_subjects_title),
                                        message = ctx.getString(R.string.empty_subjects_message)
                                    )
                                }
                            } else {
                                items(subjects, key = { it.id }) { subject ->
                                    MateriaCardItem(
                                        subject = subject,
                                        codeLabel = ctx.getString(R.string.subject_code_label),
                                        professorLabel = ctx.getString(R.string.subject_professor_label),
                                        hoursLabel = ctx.getString(R.string.subject_hours_label)
                                    )
                                }
                            }

                            item { Spacer(Modifier.height(32.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MateriaCardItem(
    subject: SubjectDto,
    codeLabel: String,
    professorLabel: String,
    hoursLabel: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: Abrir detalle de materia */ },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icono circular
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(50),
                color = AppColors.primaryGreen.copy(alpha = 0.1f)
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = AppColors.primaryGreen,
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Información de materia
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.textBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                subject.code?.let {
                    Text(
                        text = "$codeLabel $it",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                subject.professor?.let {
                    Text(
                        text = "$professorLabel $it",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                subject.weeklyHours?.let {
                    Text(
                        text = "$hoursLabel $it",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyMateriasCard(
    title: String,
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                color = Color(0xFF6B7280)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                fontSize = 13.sp,
                color = Color(0xFF9CA3AF)
            )
        }
    }
}
