package com.example.adoptia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import com.example.adoptia.ui.theme.Celeste
import com.example.adoptia.ui.theme.Lavanda
import com.example.adoptia.ui.theme.MoradoOscuro
import com.example.adoptia.ui.theme.RosaChicle
import com.example.adoptia.ui.theme.RosaPalo
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

// Convierte bytes de una imagen (JPG/PNG) a imagen de Compose
@OptIn(ExperimentalResourceApi::class)
fun bytesAImagen(bytes: ByteArray): ImageBitmap? =
    try {
        bytes.decodeToImageBitmap()
    } catch (ex: Throwable) {
        null
    }

// Convierte la foto en Base64 (como viene del backend) a imagen
@OptIn(ExperimentalEncodingApi::class)
fun base64AImagen(base64: String?): ImageBitmap? =
    if (base64.isNullOrBlank()) {
        null
    } else {
        try {
            bytesAImagen(Base64.decode(base64))
        } catch (ex: Throwable) {
            null
        }
    }

// Convierte bytes a Base64 para mandarlos al backend
@OptIn(ExperimentalEncodingApi::class)
fun bytesABase64(bytes: ByteArray): String = Base64.encode(bytes)

// Muestra la foto de la mascota. Si no tiene, muestra un degradado con la inicial.
// La forma (esquinas) se la pone quien la usa con Modifier.clip(...)
@Composable
fun FotoMascota(fotoBase64: String?, nombre: String, modifier: Modifier = Modifier) {
    val imagen = remember(fotoBase64) { base64AImagen(fotoBase64) }
    FotoMascotaImagen(imagen, nombre, modifier)
}

@Composable
fun FotoMascotaImagen(imagen: ImageBitmap?, nombre: String, modifier: Modifier = Modifier) {
    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = "Foto de $nombre",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(Brush.linearGradient(listOf(RosaPalo, RosaChicle, Lavanda, Celeste))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nombre.trim().take(1).uppercase().ifEmpty { "?" },
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MoradoOscuro
            )
        }
    }
}