package com.example.adoptia.notificaciones

// En esta plataforma no hay notificación del sistema:
// solo se ve el aviso dentro de la app.
actual fun pedirPermisoNotificaciones() {}

actual fun mostrarNotificacion(titulo: String, mensaje: String) {
    println("Notificación: $titulo - $mensaje")
}