package com.example.adoptia.notificaciones

import com.example.adoptia.data.remote.MascotaDto
import com.example.adoptia.data.remote.SolicitudDto
import com.example.adoptia.ui.viewmodel.MascotasUiState

// Un aviso: el emoji solo va en la notificación del sistema
// (en la web, Compose no tiene letra para emojis).
data class Aviso(
    val emoji: String,
    val titulo: String,
    val mensaje: String
)

// Mensajes bonitos. {n} = nombre, {t} = tipo, {e} = edad, {r} = refugio
object Avisos {

    private val nuevaMascota = listOf(
        Aviso("🐾", "¡Alguien nuevo llegó!", "{n} acaba de llegar a {r} y está buscando un hogar. ¿Será contigo?"),
        Aviso("💖", "¡Amor a primera vista!", "Conoce a {n}, {t} de {e}. Te está esperando en Adoptia."),
        Aviso("🏡", "{n} busca familia", "Un nuevo {t} está listo para llenar tu casa de alegría."),
        Aviso("✨", "¡Nueva carita en Adoptia!", "{n} ya tiene su foto publicada. Entra a verla antes que nadie."),
        Aviso("🐶", "Psst... {n} quiere conocerte", "Dale un vistazo, tal vez sea tu nuevo mejor amigo."),
        Aviso("🌟", "¡Llegó {n}!", "{r} acaba de publicar a {n}. ¡No te quedes sin conocer a esta ternura!"),
        Aviso("🥰", "Una colita se mueve por ti", "{n} ({t}, {e}) está buscando a alguien como tú.")
    )

    private val aprobada = listOf(
        Aviso("🎉", "¡Felicidades! Tu adopción fue aprobada", "{r} aceptó tu solicitud para {n}. ¡Ponte en contacto para conocer a tu nuevo amigo!"),
        Aviso("🏆", "¡{n} es parte de tu familia!", "Tu solicitud fue aprobada por {r}. Prepara su camita y muchos apapachos."),
        Aviso("💞", "¡Dijeron que sí!", "{n} ya te espera. {r} aprobó tu adopción.")
    )

    private val rechazada = listOf(
        Aviso("💌", "Sobre tu solicitud para {n}", "Esta vez no se pudo, pero hay muchas mascotas esperando un hogar como el tuyo."),
        Aviso("🌈", "No te desanimes", "{r} no pudo aceptar tu solicitud para {n}. ¡Tu nuevo mejor amigo sigue esperándote en Adoptia!")
    )

    fun deNuevaMascota(m: MascotaDto): Aviso = llenar(nuevaMascota.random(), m.nombre, m)
    fun deAprobada(s: SolicitudDto, m: MascotaDto?): Aviso = llenar(aprobada.random(), s.mascota, m)
    fun deRechazada(s: SolicitudDto, m: MascotaDto?): Aviso = llenar(rechazada.random(), s.mascota, m)

    private fun llenar(plantilla: Aviso, nombre: String, m: MascotaDto?): Aviso {
        fun cambiar(texto: String) = texto
            .replace("{n}", nombre)
            .replace("{t}", m?.tipo?.lowercase() ?: "amigo")
            .replace("{e}", m?.edad ?: "")
            .replace("{r}", m?.refugio ?: "El refugio")
        return Aviso(plantilla.emoji, cambiar(plantilla.titulo), cambiar(plantilla.mensaje))
    }
}

// Compara lo que había antes con lo nuevo y regresa los avisos para el CLIENTE:
// mascotas nuevas y solicitudes suyas que pasaron de PENDIENTE a APROBADA o RECHAZADA.
class VigilanteCliente(private val cliente: String) {

    private var mascotasConocidas: Set<Int>? = null       // null = todavía no hay "foto" inicial
    private val estadosSolicitudes = mutableMapOf<Int, String>()

    fun revisar(estado: MascotasUiState): List<Aviso> {
        val avisos = mutableListOf<Aviso>()

        // 1) Mascotas nuevas (la primera vez solo se guardan, no se avisa)
        val conocidas = mascotasConocidas
        if (conocidas != null) {
            estado.mascotas
                .filter { it.id !in conocidas }
                .forEach { avisos.add(Avisos.deNuevaMascota(it)) }
        }
        mascotasConocidas = estado.mascotas.map { it.id }.toSet()

        // 2) Solicitudes del cliente que cambiaron de estado
        estado.solicitudes
            .filter { it.cliente == cliente }
            .forEach { s ->
                val antes = estadosSolicitudes[s.id]
                if (antes == "PENDIENTE" && s.estado != "PENDIENTE") {
                    val mascota = estado.mascotas.find { it.id == s.mascotaId }
                    avisos.add(
                        if (s.estado == "APROBADA") Avisos.deAprobada(s, mascota)
                        else Avisos.deRechazada(s, mascota)
                    )
                }
                estadosSolicitudes[s.id] = s.estado
            }

        return avisos
    }
}