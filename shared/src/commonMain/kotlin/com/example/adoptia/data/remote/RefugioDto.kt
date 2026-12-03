package com.example.adoptia.data.remote

import kotlinx.serialization.Serializable

// Refugio con sus datos de contacto
@Serializable
data class RefugioDto(
    val usuario: String,
    val nombre: String,
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = ""
)

// Lo que manda el administrador para registrar un refugio
@Serializable
data class NuevoRefugioDto(
    val usuario: String,
    val password: String,
    val nombre: String,
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = ""
)