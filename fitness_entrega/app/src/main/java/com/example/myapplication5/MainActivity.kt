package com.example.myapplication5

import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication5.ui.theme.MyApplication5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplication5Theme {
                var pantalla by remember { mutableStateOf("login") }
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    when (pantalla) {
                        "login" -> LoginScreen(
                            modifier = Modifier.padding(padding),
                            onLoginSuccess = { pantalla = "registro" }
                        )
                        "registro" -> RegistroScreen(
                            modifier = Modifier.padding(padding),
                            onLogout = { pantalla = "login" },
                            onIrAGalla = { pantalla = "galla" }
                        )
                        "galla" -> GallaScreen(
                            modifier = Modifier.padding(padding),
                            onBack = { pantalla = "registro" }
                        )
                    }
                }
            }
        }
    }
}

// --- 1. PANTALLA DE LOGIN (SIN CAMBIOS) ---
@Composable
fun LoginScreen(modifier: Modifier = Modifier, onLoginSuccess: () -> Unit) {
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F2F5))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Bienvenido",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF1976D2),
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (usuario.trim() == "admin" && password.trim() == "1234") {
                    onLoginSuccess()
                } else {
                    mensaje = "❌ Credenciales incorrectas"
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
        ) {
            Text("Iniciar Sesión", fontSize = 18.sp)
        }
        if (mensaje.isNotEmpty()) {
            Text(
                mensaje,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

// --- 2. PANTALLA DE REGISTRO (SIN CAMBIOS) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
    onIrAGalla: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("Masculino") }
    var resultado by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                "Formulario de Registro",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF388E3C)
            )
            Spacer(Modifier.height(20.dp))
        }
        item {
            OutlinedTextField(
                nombre, { nombre = it },
                label = { Text("Nombre Completo") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
        item {
            Text("Sexo:", modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(sexo == "Masculino", onClick = { sexo = "Masculino" })
                Text("M")
                Spacer(Modifier.width(20.dp))
                RadioButton(sexo == "Femenino", onClick = { sexo = "Femenino" })
                Text("F")
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            Button(
                onClick = { onIrAGalla() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) { Text("Ir a Pantalla Galla") }
            Spacer(Modifier.height(12.dp))
        }
        item {
            Button(
                onClick = { resultado = "Registrado: $nombre ($sexo)" },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
            ) { Text("Registrar") }
        }
        if (resultado.isNotEmpty()) {
            item {
                Text(resultado, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
            }
        }
        item {
            TextButton(onClick = onLogout) {
                Text("Cerrar Sesión", color = Color.Red)
            }
        }
    }
}

// --- 3. PANTALLA GALLA — TEMA FITNESS ---
@Composable
fun GallaScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var showPopup by remember { mutableStateOf(false) }

    // Imagenes alusivas al tema fitness/deporte
    val imagenesBanner = listOf(
        R.drawable.fitness_gym,
        R.drawable.fitness_running
    )
    val pagerState = rememberPagerState(pageCount = { imagenesBanner.size })

    Column(modifier = modifier.fillMaxSize()) {

        // --- BANNER DESLIZABLE CON IMAGENES DE FITNESS ---
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(200.dp)
        ) { page ->
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = imagenesBanner[page]),
                    contentDescription = "Imagen fitness",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = if (page == 0) "💪 Entrena con Fuerza" else "🏃 Cardio sin Límites",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Indicador de paginas
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            imagenesBanner.forEachIndexed { i, _ ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(8.dp)
                        .background(
                            color = if (i == pagerState.currentPage) Color(0xFFFF6F00)
                                    else Color.LightGray,
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                )
            }
        }

        // --- CONTENIDO CON SCROLL ---
        LazyColumn(
            modifier = Modifier.weight(1f).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    "Rutina Completa de Fitness",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Fuerza · Cardio · Motivación",
                    fontSize = 13.sp,
                    color = Color(0xFF757575)
                )
                Spacer(Modifier.height(16.dp))
            }

            // --- VIDEO DE YOUTUBE FITNESS ---
            // Video: Rutina de entrenamiento completa - Fausto Murillo
            item {
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            // Video: Rutina HIIT completa para quemar grasa - en español
                            loadUrl("https://www.youtube.com/embed/ml6cT4AZdqI")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .background(Color.Black)
                )
                Spacer(Modifier.height(16.dp))
            }

            // --- DESCRIPCION ALUSIVA AL VIDEO DE FITNESS ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "¿De qué trata este video?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFFE65100)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Esta rutina HIIT de cuerpo completo está diseñada para quemar grasa y " +
                            "ganar resistencia en menos de 30 minutos. No necesitas equipamiento: " +
                            "solo tu cuerpo y las ganas de superarte. Alterna intervalos de alta " +
                            "intensidad con periodos de descanso activo para maximizar la quema " +
                            "calórica incluso después del entrenamiento. ¡Ideal para todos los niveles!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4E342E)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Botón de detalles
            item {
                Button(
                    onClick = { showPopup = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                ) {
                    Text("Ver Consejos del Entrenamiento", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // --- FOOTER ---
        Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFFFFE0B2)) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("© 2026 - FitLife & IUE", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        }
    }

    // --- POPUP CONSEJOS ---
    if (showPopup) {
        AlertDialog(
            onDismissRequest = { showPopup = false },
            confirmButton = {
                Button(
                    onClick = { showPopup = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                ) { Text("Cerrar") }
            },
            title = { Text("Consejos del Entrenamiento", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "🔥 Calienta 5 minutos antes de empezar.\n\n" +
                    "💧 Hidrátate cada 10-15 minutos.\n\n" +
                    "😤 Descansa 30 segundos entre series.\n\n" +
                    "📈 Aumenta la intensidad poco a poco cada semana.\n\n" +
                    "🥗 Combina el ejercicio con una dieta balanceada."
                )
            }
        )
    }
}
