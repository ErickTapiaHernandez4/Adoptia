package com.example.adoptia.foto

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import java.util.UUID

// Busca la Activity a partir del contexto de Compose
private fun Context.buscarActividad(): ComponentActivity? {
    var actual: Context? = this
    while (actual is ContextWrapper) {
        if (actual is ComponentActivity) return actual
        actual = actual.baseContext
    }
    return null
}

@Composable
actual fun rememberSelectorFoto(alElegir: (ByteArray) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val alElegirActual = rememberUpdatedState(alElegir)
    val clave = remember { "selector-foto-" + UUID.randomUUID().toString() }
    val lanzador = remember { arrayOfNulls<ActivityResultLauncher<PickVisualMediaRequest>>(1) }

    // Registra el selector de fotos del sistema (no necesita permiso de almacenamiento)
    DisposableEffect(contexto) {
        val registro = contexto.buscarActividad()?.activityResultRegistry
        val nuevo = registro?.register(clave, ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                reducirFoto(contexto, uri)?.let { alElegirActual.value(it) }
            }
        }
        lanzador[0] = nuevo
        onDispose { nuevo?.unregister() }
    }

    return {
        lanzador[0]?.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}

// Reduce la foto a máximo 800 px por lado y la guarda como JPEG (~100 KB),
// para que no pese mucho al subirla a la base de datos.
private fun reducirFoto(contexto: Context, uri: Uri, maximo: Int = 800): ByteArray? {
    return try {
        val resolver = contexto.contentResolver

        // 1) Leer solo el tamaño para no cargar la foto completa en memoria.
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
        var muestreo = 1
        while (medidas.outWidth / (muestreo * 2) >= maximo && medidas.outHeight / (muestreo * 2) >= maximo) {
            muestreo *= 2
        }

        // 2) Cargar la foto ya reducida.
        val opciones = BitmapFactory.Options().apply { inSampleSize = muestreo }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: return null

        // 3) Enderezar si la cámara la guardó girada.
        val grados = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        if (grados != 0f) {
            val matriz = Matrix().apply { postRotate(grados) }
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
        }

        // 4) Ajustar al tamaño máximo.
        val factor = maximo.toFloat() / maxOf(bitmap.width, bitmap.height)
        if (factor < 1f) {
            bitmap = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * factor).toInt(),
                (bitmap.height * factor).toInt(),
                true
            )
        }

        ByteArrayOutputStream().use { salida ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, salida)
            salida.toByteArray()
        }
    } catch (ex: Exception) {
        null
    }
}