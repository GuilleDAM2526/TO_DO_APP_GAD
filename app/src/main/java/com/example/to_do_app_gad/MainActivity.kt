package com.example.to_do_app_gad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.to_do_app_gad.ui.theme.TO_DO_APP_GADTheme

// Colores globales personalizados para la aplicación
val colorGatoOscuro = Color(0xFF6A6468)
val colorGatoClaro = Color(0xFFADADB0)

// Actividad principal de la aplicación Android
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilita el diseño de pantalla completa (edge-to-edge)
        enableEdgeToEdge()

        // Contenido principal de la interfaz usando Jetpack Compose
        setContent {
            // Estado global para controlar si el tema oscuro está activado o no
            var temaOscuro by remember { mutableStateOf(false) }

            // Estado global para el color del texto de las tareas (por defecto el gris oscuro)
            var colorTextoTarea by remember { mutableStateOf(colorGatoOscuro) }

            // Aplicación del tema visual principal de Material 3
            TO_DO_APP_GADTheme(darkTheme = temaOscuro) {

                // Contenedor general que ocupa toda la pantalla con color de fondo adaptativo
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (temaOscuro) Color(0xFF1E1E1E) else Color(0xFFFAFAFA)
                ) {
                    // Controlador que gestiona la pila de pantallas (navegación)
                    val navController = rememberNavController()

                    // Grafa de navegación que define las rutas de la app
                    NavHost(navController = navController, startDestination = "login") {

                        // Ruta 1: Pantalla de Login (Inicio)
                        composable("login") {
                            LoginScreen(
                                temaOscuro = temaOscuro,
                                onNavegarATareas = { nombre, alias ->
                                    // Navega a la pantalla de tareas pasando nombre y alias en la URL
                                    // popUpTo elimina el login de la pila para que al pulsar 'atrás' no se pueda volver
                                    navController.navigate("tasks/$nombre/$alias") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Ruta 2: Pantalla de Tareas recibiendo argumentos dinámicos (nombre y alias)
                        composable(
                            route = "tasks/{nombre}/{alias}",
                            arguments = listOf(
                                navArgument("nombre") { type = NavType.StringType },
                                navArgument("alias") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            // Captura los valores pasados como parámetros desde el login
                            val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
                            val alias = backStackEntry.arguments?.getString("alias") ?: ""

                            TaskScreen(
                                nombre = nombre,
                                alias = alias,
                                temaOscuro = temaOscuro,
                                onCambioTemaOscuro = { temaOscuro = it },
                                colorTextoTarea = colorTextoTarea,
                                onCambioColorTexto = { colorTextoTarea = it },
                                onCerrarSesion = {
                                    // Navega de vuelta al login limpiando la pantalla de tareas
                                    navController.navigate("login") {
                                        popUpTo("tasks/{nombre}/{alias}") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Composable que dibuja la pantalla de inicio (Login)
@Composable
fun LoginScreen(
    temaOscuro: Boolean = false,
    onNavegarATareas: (String, String) -> Unit
) {
    // Variables de estado local para los campos de texto y mensajes de error
    var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    // Color de texto adaptado según el tema oscuro o claro
    val colorTexto = if (temaOscuro) Color.White else Color(0xFF212121)

    // Contenedor de diseño flexible basado en restricciones
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding() // Evita que los elementos se solapen con la barra de estado y de navegación
            .padding(24.dp)
    ) {
        // Creación de referencias para cada elemento visual dentro del ConstraintLayout
        val (logo, title, nameField, aliasField, errorText, continueButton) = createRefs()

        // Imagen del logotipo de la app cargada desde drawable (gato.png)
        Image(
            painter = painterResource(id = R.drawable.gato),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(96.dp)
                .constrainAs(logo) {
                    top.linkTo(parent.top, margin = 32.dp)
                    centerHorizontallyTo(parent)
                }
        )

        // Texto de bienvenida principal
        Text(
            text = "Bienvenido a To-Do App",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(logo.bottom, margin = 16.dp)
                centerHorizontallyTo(parent)
            }
        )

        // Campo de texto para introducir el nombre
        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                mensajeError = "" // Limpia el error al empezar a escribir de nuevo
            },
            label = { Text("Nombre", color = colorTexto) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorGatoOscuro,
                unfocusedBorderColor = colorGatoClaro,
                focusedLabelColor = colorTexto,
                unfocusedLabelColor = colorTexto,
                focusedTextColor = colorTexto,
                unfocusedTextColor = colorTexto
            ),
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(nameField) {
                    top.linkTo(title.bottom, margin = 48.dp)
                    centerHorizontallyTo(parent)
                }
        )

        // Campo de texto para introducir el alias
        OutlinedTextField(
            value = alias,
            onValueChange = {
                alias = it
                mensajeError = "" // Limpia el error al escribir
            },
            label = { Text("Alias", color = colorTexto) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorGatoOscuro,
                unfocusedBorderColor = colorGatoClaro,
                focusedLabelColor = colorTexto,
                unfocusedLabelColor = colorTexto,
                focusedTextColor = colorTexto,
                unfocusedTextColor = colorTexto
            ),
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(aliasField) {
                    top.linkTo(nameField.bottom, margin = 16.dp)
                    centerHorizontallyTo(parent)
                }
        )

        // Texto condicional que muestra un error si los campos están vacíos
        if (mensajeError.isNotEmpty()) {
            Text(
                text = mensajeError,
                color = Color(0xFFD32F2F),
                fontSize = 14.sp,
                modifier = Modifier.constrainAs(errorText) {
                    top.linkTo(aliasField.bottom, margin = 8.dp)
                    centerHorizontallyTo(parent)
                }
            )
        }

        // Botón de continuar que valida la información y ejecuta la navegación
        Button(
            onClick = {
                if (nombre.isBlank() || alias.isBlank()) {
                    mensajeError = "Por favor, completa todos los campos."
                } else {
                    onNavegarATareas(nombre.trim(), alias.trim())
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = colorGatoOscuro),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .constrainAs(continueButton) {
                    top.linkTo(aliasField.bottom, margin = 32.dp)
                    centerHorizontallyTo(parent)
                }
        ) {
            Text(text = "Continuar", fontSize = 16.sp, color = Color.White)
        }
    }
}

// Composable que dibuja la pantalla principal de gestión de tareas
@Composable
fun TaskScreen(
    nombre: String = "Estudiante",
    alias: String = "estudiante_dev",
    temaOscuro: Boolean = false,
    onCambioTemaOscuro: (Boolean) -> Unit = {},
    colorTextoTarea: Color = colorGatoOscuro,
    onCambioColorTexto: (Color) -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    // Estado local para el texto de la nueva tarea que se está escribiendo
    var textoTareaNueva by remember { mutableStateOf("") }

    // Estado local que almacena la lista de tareas añadidas
    var tareas by remember { mutableStateOf(listOf<String>()) }

    // Estados para controlar la visibilidad del menú desplegable y del diálogo de preferencias
    var menuExpandido by remember { mutableStateOf(false) }
    var mostrarDialogoPreferencias by remember { mutableStateOf(false) }

    // Estado para almacenar temporalmente la tarea que el usuario desea borrar (activa el AlertDialog)
    var tareaAEliminar by remember { mutableStateOf<String?>(null) }

    // Definición de colores locales según el tema (claro u oscuro)
    val colorSuperficie = if (temaOscuro) colorGatoOscuro else colorGatoClaro
    val colorTarjeta = if (temaOscuro) Color(0xFF4A4448) else Color(0xFFFFFFFF)
    val colorTexto = if (temaOscuro) Color.White else Color(0xFF212121)
    val colorTextoSecundario = if (temaOscuro) colorGatoClaro else Color(0xFF616161)

    // Estructura visual base de Material Design
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Barra superior personalizada (Top Bar)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorSuperficie,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mis Tareas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorTexto
                    )

                    // Menú desplegable de opciones (Preferencias y Cerrar sesión)
                    Box {
                        IconButton(onClick = { menuExpandido = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menú", tint = colorTexto)
                        }
                        DropdownMenu(
                            expanded = menuExpandido,
                            onDismissRequest = { menuExpandido = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Preferencias") },
                                onClick = {
                                    menuExpandido = false
                                    mostrarDialogoPreferencias = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                onClick = {
                                    menuExpandido = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                }
            }

            // Contenedor principal con ConstraintLayout para organizar los elementos de la tarea
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                val (welcomeCard, addRow, labelList, listContainer) = createRefs()

                // Tarjeta superior que muestra el saludo personalizado con nombre y alias
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .constrainAs(welcomeCard) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        },
                    colors = CardDefaults.cardColors(containerColor = colorSuperficie)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "¡Hola, $nombre!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorTexto
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Alias: @$alias",
                            fontSize = 14.sp,
                            color = colorTextoSecundario
                        )
                    }
                }

                // Fila que contiene el campo de texto para nueva tarea y el botón "Añadir"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .constrainAs(addRow) {
                            top.linkTo(welcomeCard.bottom, margin = 16.dp)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textoTareaNueva,
                        onValueChange = { textoTareaNueva = it },
                        label = { Text("Nueva tarea", color = colorTexto) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorGatoOscuro,
                            unfocusedBorderColor = colorGatoClaro,
                            focusedLabelColor = colorTexto,
                            unfocusedLabelColor = colorTexto,
                            focusedTextColor = colorTexto,
                            unfocusedTextColor = colorTexto
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    Button(
                        onClick = {
                            // Añade la tarea a la lista si no está vacía y limpia el campo
                            if (textoTareaNueva.isNotBlank()) {
                                tareas = tareas + textoTareaNueva.trim()
                                textoTareaNueva = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colorGatoOscuro),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", color = Color.White)
                    }
                }

                // Título de la sección de la lista con el contador de tareas
                Text(
                    text = "Lista de Tareas (${tareas.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colorTexto,
                    modifier = Modifier.constrainAs(labelList) {
                        top.linkTo(addRow.bottom, margin = 16.dp)
                        start.linkTo(parent.start)
                    }
                )

                // Contenedor adaptable que ocupa la parte inferior para mostrar la lista de tareas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .constrainAs(listContainer) {
                            top.linkTo(labelList.bottom, margin = 8.dp)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            height = Dimension.fillToConstraints
                        }
                ) {
                    if (tareas.isEmpty()) {
                        // Mensaje cuando no hay tareas agregadas
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay tareas pendientes.\n¡Añade una arriba!",
                                color = colorTextoSecundario,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        // Lista desplazable eficiente (LazyColumn) para mostrar las tareas
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(tareas) { tarea ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = colorTarjeta),
                                    elevation = CardDefaults.cardElevation(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = tarea,
                                            color = colorTexto,
                                            fontSize = 16.sp,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )

                                        // Icono de papelera para iniciar el borrado de la tarea
                                        IconButton(
                                            onClick = { tareaAEliminar = tarea }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Borrar tarea",
                                                tint = Color(0xFFD32F2F)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cuadro de diálogo (AlertDialog) para configurar las Preferencias
        if (mostrarDialogoPreferencias) {
            var colorSeleccionado by remember {
                mutableStateOf(
                    when (colorTextoTarea) {
                        Color.Red -> "Rojo"
                        Color(0xFF388E3C) -> "Verde"
                        else -> "Gris"
                    }
                )
            }
            var esOscuro by remember { mutableStateOf(temaOscuro) }

            AlertDialog(
                onDismissRequest = { mostrarDialogoPreferencias = false },
                title = { Text("Preferencias") },
                text = {
                    Column {
                        Text("Color del texto de las tareas:", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = colorSeleccionado == "Rojo",
                                onClick = { colorSeleccionado = "Rojo" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Rojo", color = Color.Red)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = colorSeleccionado == "Verde",
                                onClick = { colorSeleccionado = "Verde" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verde", color = Color(0xFF388E3C))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = colorSeleccionado == "Gris",
                                onClick = { colorSeleccionado = "Gris" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gris", color = colorGatoOscuro)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Modo oscuro", fontWeight = FontWeight.Bold)
                            Switch(
                                checked = esOscuro,
                                onCheckedChange = { esOscuro = it }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val nuevoColor = when (colorSeleccionado) {
                                "Rojo" -> Color.Red
                                "Verde" -> Color(0xFF388E3C)
                                else -> colorGatoOscuro
                            }
                            onCambioColorTexto(nuevoColor)
                            onCambioTemaOscuro(esOscuro)
                            mostrarDialogoPreferencias = false
                        }
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoPreferencias = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Cuadro de diálogo (AlertDialog) para confirmar el borrado de una tarea
        if (tareaAEliminar != null) {
            AlertDialog(
                onDismissRequest = { tareaAEliminar = null },
                title = { Text("Confirmar borrado") },
                text = { Text("¿Seguro que quieres borrar esta tarea?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            // Filtra la lista eliminando la tarea seleccionada
                            tareas = tareas.filter { it != tareaAEliminar }
                            tareaAEliminar = null
                        }
                    ) {
                        Text("Borrar", color = Color(0xFFD32F2F))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { tareaAEliminar = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

// Vista previa para la pantalla de inicio (Login)
@Preview(showBackground = true, name = "Login Screen Preview")
@Composable
fun LoginScreenPreview() {
    TO_DO_APP_GADTheme {
        LoginScreen(onNavegarATareas = { _, _ -> })
    }
}

// Vista previa para la pantalla de tareas en modo claro
@Preview(showBackground = true, name = "Task Screen Preview")
@Composable
fun TaskScreenPreview() {
    TO_DO_APP_GADTheme {
        TaskScreen()
    }
}

// Vista previa para la pantalla de tareas en modo oscuro
@Preview(
    showBackground = true,
    name = "Task Screen Dark Preview",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun TaskScreenDarkPreview() {
    TO_DO_APP_GADTheme(darkTheme = true) {
        TaskScreen(temaOscuro = true)
    }
}

// Vista previa del flujo completo de navegación entre pantallas
@Preview(showBackground = true, name = "App Navigation Preview")
@Composable
fun AppNavigationPreview() {
    TO_DO_APP_GADTheme {
        val navController = rememberNavController()
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFFAFAFA)
        ) {
            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(
                        onNavegarATareas = { nombre, alias ->
                            navController.navigate("tasks/$nombre/$alias")
                        }
                    )
                }
                composable(
                    route = "tasks/{nombre}/{alias}",
                    arguments = listOf(
                        navArgument("nombre") { type = NavType.StringType },
                        navArgument("alias") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
                    val alias = backStackEntry.arguments?.getString("alias") ?: ""
                    TaskScreen(
                        nombre = nombre,
                        alias = alias,
                        temaOscuro = false,
                        onCambioTemaOscuro = {},
                        colorTextoTarea = colorGatoOscuro,
                        onCambioColorTexto = {},
                        onCerrarSesion = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
