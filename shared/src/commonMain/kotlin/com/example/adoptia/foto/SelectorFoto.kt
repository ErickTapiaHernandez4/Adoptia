package com.example.adoptia.foto

import androidx.compose.runtime.Composable

/**
 * Regresa una función que abre la galería (o el explorador de archivos) para elegir una foto.
 * Cuando el usuario elige una, se llama a [alElegir] con los bytes de la imagen.
 * Cada plataforma lo hace a su manera (expect/actual).
 */
@Composable
expect fun rememberSelectorFoto(alElegir: (ByteArray) -> Unit): () -> Unit