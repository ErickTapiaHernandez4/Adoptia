package com.example.adoptia.notificaciones

// En la web se usan las notificaciones del navegador (Notification API).

private fun pedirPermisoNavegador(): Unit = js(
    """{
    if ('Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission();
    }
}"""
)

private fun notificarNavegador(titulo: String, mensaje: String): Unit = js(
    """{
    if ('Notification' in window && Notification.permission === 'granted') {
        new Notification(titulo, { body: mensaje });
    }
}"""
)

actual fun pedirPermisoNotificaciones() = pedirPermisoNavegador()

actual fun mostrarNotificacion(titulo: String, mensaje: String) = notificarNavegador(titulo, mensaje)