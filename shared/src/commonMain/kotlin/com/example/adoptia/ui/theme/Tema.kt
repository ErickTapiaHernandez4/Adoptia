package com.example.adoptia.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Paleta "Tierno y dulce" ----------
val RosaPalo = Color(0xFFFADADD)
val RosaChicle = Color(0xFFF8C8DC)
val Crema = Color(0xFFFFF1E6)
val Lavanda = Color(0xFFCDB4DB)
val Celeste = Color(0xFFA2D2FF)

// Textos oscuros para que se lean bien sobre los colores pastel
val MoradoOscuro = Color(0xFF3B2A4A)
val MoradoMedio = Color(0xFF6B5579)

// Colores para el estado de las solicitudes
val ColorPendiente = Color(0xFFB7791F)
val ColorAprobada = Color(0xFF2E7D32)
val ColorRechazada = Color(0xFFC62828)

// Nombres anteriores (por si alguna pantalla todavía los usa)
val Naranja = Lavanda
val NaranjaClaro = RosaPalo
val VerdeAzulado = Celeste
val VerdeAzuladoClaro = RosaChicle
val CafeOscuro = MoradoOscuro

private val Colores = lightColorScheme(
    primary = Lavanda,                 // botones principales
    onPrimary = MoradoOscuro,          // texto de los botones
    primaryContainer = RosaPalo,
    onPrimaryContainer = MoradoOscuro,
    secondary = Celeste,               // botones secundarios / detalles
    onSecondary = MoradoOscuro,
    secondaryContainer = RosaChicle,
    onSecondaryContainer = MoradoOscuro,
    background = Crema,                // fondo de todas las pantallas
    onBackground = MoradoOscuro,
    surface = Color.White,             // tarjetas y campos de texto
    onSurface = MoradoOscuro,
    surfaceVariant = RosaPalo,
    onSurfaceVariant = MoradoMedio,
    outline = Color(0xFFB39BC4),       // borde de los campos de texto
    error = Color(0xFFBA1A1A),
)

// ---------- Esquinas redondeadas ----------
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),    // campos de texto y botones
    medium = RoundedCornerShape(16.dp),   // tarjetas
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ---------- Letras: títulos en negritas ----------
private val base = Typography()
private val Letras = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
)

// Envuelve toda la app: aplica colores, formas y letras, y pinta el fondo crema.
@Composable
fun AdoptiaTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, shapes = Formas, typography = Letras) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            contenido()
        }
    }
}