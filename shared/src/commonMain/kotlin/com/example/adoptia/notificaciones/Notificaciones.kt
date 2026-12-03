package com.example.adoptia.notificaciones

// Notificaciones del sistema. Cada plataforma las muestra a su manera (expect/actual).

/** Pide permiso para mostrar notificaciones (Android 13+ y navegador). */
expect fun pedirPermisoNotificaciones()

/** Muestra una notificación con título y mensaje. */
expect fun mostrarNotificacion(titulo: String, mensaje: String)