package com.example.to_do_app_gad

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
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
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.to_do_app_gad.ui.theme.TO_DO_APP_GADTheme

val colorGatoOscuro = Color(0xFF6A6468)
val colorGatoClaro = Color(0xFFADADB0)

class MainActivity : ComponentActivity() {

    private val CHANNEL_ID = "canal_inactividad"

    @SuppressLint("MissingPermission")
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) showNotification()
        }
    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        createNotificationChannel()

        setContent {
            var temaOscuro by remember { mutableStateOf(false) }
            var colorTextoTarea by remember { mutableStateOf(colorGatoOscuro) }

            TO_DO_APP_GADTheme(darkTheme = temaOscuro) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (temaOscuro) Color(0xFF1E1E1E) else Color(0xFFFAFAFA)
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "login") {


                        composable("login") {
                            LoginScreen(
                                temaOscuro = temaOscuro,
                                onNavegarATareas = { nombre, alias ->
                                    navController.navigate("tasks/$nombre/$alias") {
                                        popUpTo("login") { inclusive = true }
                                    }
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
                                temaOscuro = temaOscuro,
                                onCambioTemaOscuro = { temaOscuro = it },
                                colorTextoTarea = colorTextoTarea,
                                onCambioColorTexto = { colorTextoTarea = it },
                                // Lógica exacta del profesor aplicada al temporizador en vez de a un botón
                                onVerificarInactividad = {
                                    if (Build.VERSION.SDK_INT >= 33 &&
                                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                                        != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        showNotification()
                                    }
                                },
                                onCerrarSesion = {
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

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Aviso de inactividad"
            val descriptionText = "Muestra recordatorios cuando pasa tiempo sin añadir tareas"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.gato)
            .setContentTitle("Recordatorio TO-DO ⏰")
            .setContentText("Hace rato que no añades ninguna tarea")
            .setPriority(NotificationCompat.PRIORITY_HIGH) // 👈 IMPORTANTE
            .setAutoCancel(true)

        val manager = NotificationManagerCompat.from(this)
        manager.notify(1, builder.build())
    }
}

@Composable
fun LoginScreen(
    temaOscuro: Boolean = false,
    onNavegarATareas: (String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    val colorTexto = if (temaOscuro) Color.White else Color(0xFF212121)

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp)
    ) {
        val (logo, title, nameField, aliasField, errorText, continueButton) = createRefs()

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

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                mensajeError = ""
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

        OutlinedTextField(
            value = alias,
            onValueChange = {
                alias = it
                mensajeError = ""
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

@Composable
fun TaskScreen(
    nombre: String = "Estudiante",
    alias: String = "estudiante_dev",
    temaOscuro: Boolean = false,
    onCambioTemaOscuro: (Boolean) -> Unit = {},
    colorTextoTarea: Color = colorGatoOscuro,
    onCambioColorTexto: (Color) -> Unit = {},
    onVerificarInactividad: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    var textoTareaNueva by remember { mutableStateOf("") }
    var textoBusqueda by remember { mutableStateOf("") }
    var tareas by remember { mutableStateOf(listOf<String>()) }

    var menuExpandido by remember { mutableStateOf(false) }
    var mostrarDialogoPreferencias by remember { mutableStateOf(false) }

    var tareaAEliminar by remember { mutableStateOf<String?>(null) }

    val colorSuperficie = if (temaOscuro) colorGatoOscuro else colorGatoClaro
    val colorTarjeta = if (temaOscuro) colorGatoOscuro else Color(0xFFFFFFFF)
    val colorTexto = if (temaOscuro) Color.White else Color(0xFF212121)
    val colorTextoSecundario = if (temaOscuro) colorGatoClaro else Color(0xFF616161)

    val tareasFiltradas = if (textoBusqueda.isBlank()) {
        tareas
    } else {
        tareas.filter { it.contains(textoBusqueda, ignoreCase = true) }
    }


    LaunchedEffect(tareas) {
        kotlinx.coroutines.delay(180_000L)
        onVerificarInactividad()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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

            ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                val (welcomeCard, searchField, addRow, labelList, listContainer) = createRefs()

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

                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    label = { Text("Buscar tarea", color = colorTexto) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = colorTexto) },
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
                        .constrainAs(searchField) {
                            top.linkTo(welcomeCard.bottom, margin = 12.dp)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .constrainAs(addRow) {
                            top.linkTo(searchField.bottom, margin = 12.dp)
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

                Text(
                    text = "Lista de Tareas (${tareasFiltradas.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colorTexto,
                    modifier = Modifier.constrainAs(labelList) {
                        top.linkTo(addRow.bottom, margin = 12.dp)
                        start.linkTo(parent.start)
                    }
                )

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
                    if (tareasFiltradas.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (tareas.isEmpty()) "No hay tareas pendientes.\n¡Añade una arriba!" else "No se encontraron tareas coincidentes.",
                                color = colorTextoSecundario,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(tareasFiltradas) { tarea ->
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

        if (tareaAEliminar != null) {
            AlertDialog(
                onDismissRequest = { tareaAEliminar = null },
                title = { Text("Confirmar borrado") },
                text = { Text("¿Seguro que quieres borrar esta tarea?") },
                confirmButton = {
                    TextButton(
                        onClick = {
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

@Preview(showBackground = true, name = "Login Screen Preview")
@Composable
fun LoginScreenPreview() {
    TO_DO_APP_GADTheme {
        LoginScreen(onNavegarATareas = { _, _ -> })
    }
}

@Preview(showBackground = true, name = "Task Screen Preview")
@Composable
fun TaskScreenPreview() {
    TO_DO_APP_GADTheme {
        TaskScreen()
    }
}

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
