package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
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
import cr.una.example.pai.domain.model.User
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage
import cr.una.example.pai.presentation.viewmodel.UsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: UsersViewModel = hiltViewModel()
) {
    val currentLanguage = rememberCurrentLanguage()

    var searchQuery by remember { mutableStateOf("") }
    var filteredUsers by remember { mutableStateOf<List<User>?>(null) }

    val usersResult by viewModel.users.collectAsState()
    val loading by viewModel.loading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Scaffold(
            modifier = modifier,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = ctx.getString(cr.una.example.pai.R.string.user_management),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = AppColors.textBlack
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FA))
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = ctx.getString(cr.una.example.pai.R.string.manage_users_and_monitor),
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(Modifier.height(16.dp))

                val usersList = (filteredUsers ?: usersResult?.getOrNull()).orEmpty()
                val total = usersList.size
                val activos = usersList.count { it.active != false }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        value = total.toString(),
                        label = ctx.getString(cr.una.example.pai.R.string.total_users),
                        color = AppColors.primaryGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = activos.toString(),
                        label = ctx.getString(cr.una.example.pai.R.string.actives),
                        color = Color(0xFF16A34A),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Buscador
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text(ctx.getString(cr.una.example.pai.R.string.search_user_placeholder)) }
                    )

                    Button(
                        onClick = {
                            val query = searchQuery.trim()
                            when {
                                query.isEmpty() -> {
                                    filteredUsers = null
                                    viewModel.refresh()
                                }
                                query.contains("@") -> {
                                    filteredUsers = null
                                    viewModel.searchByEmail(query)
                                }
                                query.length in 24..40 && query.any { it == '-' } -> {
                                    filteredUsers = null
                                    viewModel.getById(query)
                                }
                                else -> {
                                    val base = usersResult?.getOrNull().orEmpty()
                                    filteredUsers = base.filter { u ->
                                        u.fullName.contains(query, ignoreCase = true) ||
                                                u.email.contains(query, ignoreCase = true)
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.primaryGreen)
                    ) {
                        Text(ctx.getString(cr.una.example.pai.R.string.search), color = Color.White)
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                }

                error?.let {
                    Text(text = it, color = Color(0xFFB91C1C), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                }

                Text(
                    text = ctx.getString(cr.una.example.pai.R.string.registered_users),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(usersList, key = { it.id }) { usuario ->
                        UsuarioCard(
                            ctx = ctx,
                            usuario = usuario,
                            onToggleActive = { viewModel.toggleActive(usuario) },
                            onDelete = { viewModel.deleteUser(usuario.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 13.sp, color = color)
        }
    }
}

@Composable
fun UsuarioCard(
    ctx: android.content.Context,
    usuario: User,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = AppColors.primaryGreen.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            usuario.initials,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.primaryGreen
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(usuario.fullName, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        val active = usuario.active != false
                        val badgeColor = if (active) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                        val labelColor = if (active) Color(0xFF16A34A) else Color(0xFFB91C1C)
                        Box(
                            modifier = Modifier
                                .background(badgeColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (active) ctx.getString(cr.una.example.pai.R.string.active) else ctx.getString(
                                    cr.una.example.pai.R.string.inactive
                                ),
                                fontSize = 11.sp,
                                color = labelColor
                            )
                        }
                    }
                    Text(
                        usuario.email,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        usuario.primaryRoleLabel,
                        fontSize = 13.sp,
                        color = if (usuario.primaryRoleLabel == "Administrador") Color(0xFFB91C1C) else AppColors.primaryGreen
                    )
                }
            }
            Box {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.clickable { menuExpanded = true }
                )
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (usuario.active != false)
                                    ctx.getString(cr.una.example.pai.R.string.deactivate)
                                else
                                    ctx.getString(cr.una.example.pai.R.string.activate)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleActive()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(ctx.getString(cr.una.example.pai.R.string.delete), color = Color(0xFFB91C1C)) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = Color(0xFFB91C1C)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
