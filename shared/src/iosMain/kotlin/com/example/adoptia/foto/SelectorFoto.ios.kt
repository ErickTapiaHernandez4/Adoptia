package com.example.adoptia.foto

import androidx.compose.runtime.Composable

// En iOS no lo implementamos (la app se prueba en Android).
@Composable
actual fun rememberSelectorFoto(alElegir: (ByteArray) -> Unit): () -> Unit = {}