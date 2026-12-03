package com.example.adoptia.foto

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

// En escritorio abre la ventana normal para elegir un archivo.
@Composable
actual fun rememberSelectorFoto(alElegir: (ByteArray) -> Unit): () -> Unit {
    val alElegirActual = rememberUpdatedState(alElegir)
    return {
        val dialogo = FileDialog(null as Frame?, "Elige una foto", FileDialog.LOAD)
        dialogo.isVisible = true
        val archivo = dialogo.file
        if (archivo != null) {
            alElegirActual.value(File(dialogo.directory, archivo).readBytes())
        }
    }
}