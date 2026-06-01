package cr.una.example.pai.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import cr.una.example.pai.R
import cr.una.example.pai.presentation.ui.theme.AppColors
import cr.una.example.pai.presentation.utils.LocalizedContext
import cr.una.example.pai.presentation.utils.rememberCurrentLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarUsuarioScreen(
    navController: NavController
) {
    val currentLanguage = rememberCurrentLanguage()

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var carrera by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var universidad by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }

    LocalizedContext(language = currentLanguage.value) { ctx ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(ctx.getString(R.string.edit), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(ctx.getString(R.string.user_editing), fontSize = 13.sp, color = Color.Gray)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FA))
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(ctx.getString(R.string.full_name)) },
                    placeholder = { Text(ctx.getString(R.string.your_full_name)) },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text(ctx.getString(R.string.email)) },
                    placeholder = { Text(ctx.getString(R.string.email_placeholder)) },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = carrera,
                        onValueChange = { carrera = it },
                        label = { Text(ctx.getString(R.string.degree)) },
                        placeholder = { Text(ctx.getString(R.string.degree_placeholder)) },
                        leadingIcon = { Icon(Icons.Filled.School, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = anio,
                        onValueChange = { anio = it },
                        label = { Text(ctx.getString(R.string.year)) },
                        placeholder = { Text("1-5") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = universidad,
                    onValueChange = { universidad = it },
                    label = { Text(ctx.getString(R.string.university)) },
                    placeholder = { Text(ctx.getString(R.string.university_placeholder)) },
                    leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text(ctx.getString(R.string.password)) },
                    placeholder = { Text("••••••••") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                            Icon(
                                if (mostrarContrasena) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = confirmarContrasena,
                    onValueChange = { confirmarContrasena = it },
                    label = { Text(ctx.getString(R.string.confirm_password)) },
                    placeholder = { Text("••••••••") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        // Lógica para guardar cambios (igual a la tuya)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827))
                ) {
                    Text(
                        text = ctx.getString(R.string.edit_user),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
