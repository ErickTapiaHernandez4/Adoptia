package com.example.adoptia.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.adoptia.sensor.ActividadBiometria

private const val CANAL = "adoptia_avisos"
private var siguienteId = 1

actual fun pedirPermisoNotificaciones() {
    val actividad = ActividadBiometria.actividad ?: return
    // Desde Android 13 hay que pedir permiso para mostrar notificaciones
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(actividad, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(actividad, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
    }
}

actual fun mostrarNotificacion(titulo: String, mensaje: String) {
    val contexto = ActividadBiometria.actividad?.applicationContext ?: return

    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) return

    val gestor = contexto.getSystemService(NotificationManager::class.java) ?: return

    // Canal de notificaciones (obligatorio desde Android 8)
    if (Build.VERSION.SDK_INT >= 26) {
        val canal = NotificationChannel(CANAL, "Adopciones y mascotas nuevas", NotificationManager.IMPORTANCE_HIGH)
        canal.description = "Avisos de Adoptia"
        gestor.createNotificationChannel(canal)
    }

    // Al tocar la notificación se abre la app
    val abrirApp = contexto.packageManager.getLaunchIntentForPackage(contexto.packageName)
    val alTocar = abrirApp?.let {
        PendingIntent.getActivity(
            contexto, 0, it,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    val notificacion = NotificationCompat.Builder(contexto, CANAL)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(alTocar)
        .build()

    gestor.notify(siguienteId++, notificacion)
}