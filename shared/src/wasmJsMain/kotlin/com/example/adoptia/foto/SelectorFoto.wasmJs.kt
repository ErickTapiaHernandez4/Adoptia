package com.example.adoptia.foto

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

// Código JavaScript: abre la ventana del navegador para elegir una imagen
// y regresa la imagen como texto "data:image/...;base64,XXXX".
private fun abrirSelectorDelNavegador(alTerminar: (String) -> Unit): Unit = js(
    """{
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/*';
    input.onchange = () => {
        const archivo = input.files && input.files[0];
        if (!archivo) return;
        const lector = new FileReader();
        lector.onload = () => alTerminar(lector.result);
        lector.readAsDataURL(archivo);
    };
    input.click();
}"""
)

@OptIn(ExperimentalEncodingApi::class)
@Composable
actual fun rememberSelectorFoto(alElegir: (ByteArray) -> Unit): () -> Unit {
    val alElegirActual = rememberUpdatedState(alElegir)
    return {
        abrirSelectorDelNavegador { dataUrl ->
            val base64 = dataUrl.substringAfter("base64,", "")
            if (base64.isNotEmpty()) {
                alElegirActual.value(Base64.decode(base64))
            }
        }
    }
}