package com.example.adoptia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adoptia.data.remote.MascotaDto
import com.example.adoptia.data.remote.NuevoRefugioDto
import com.example.adoptia.data.remote.RefugioDto
import com.example.adoptia.data.remote.SolicitudDto
import com.example.adoptia.data.repository.MascotaRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class MascotasUiState(
    val mascotas: List<MascotaDto> = emptyList(),
    val solicitudes: List<SolicitudDto> = emptyList(),
    val refugios: List<RefugioDto> = emptyList(),
    val mensaje: String? = null,
    val cargando: Boolean = false,
    val actualizado: Int = 0          // sube cada vez que llegan datos nuevos del backend
)

class MascotaViewModel(
    private val repository: MascotaRepository = MascotaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(MascotasUiState())
    val estado: StateFlow<MascotasUiState> = _estado

    fun cargar() = ejecutar(null) { }

    // Vuelve a pedir las listas sin mostrar la barra de carga (para las notificaciones)
    fun refrescar() {
        viewModelScope.launch {
            try {
                val mascotas = repository.mascotas()
                val solicitudes = repository.solicitudes()
                val refugios = repository.refugios()
                _estado.value = _estado.value.copy(
                    mascotas = mascotas,
                    solicitudes = solicitudes,
                    refugios = refugios,
                    actualizado = _estado.value.actualizado + 1
                )
            } catch (e: Throwable) {
                // Si falla, se intenta en la siguiente vuelta
            }
        }
    }

    // Cliente
    fun adoptar(mascotaId: Int, cliente: String) =
        ejecutar("Solicitud enviada") { repository.crearSolicitud(mascotaId, cliente) }

    // Refugio
    fun agregarMascota(mascota: MascotaDto, alTerminar: (Boolean) -> Unit = {}) =
        ejecutar("Mascota publicada", alTerminar) { repository.agregarMascota(mascota) }

    fun eliminarMascota(id: Int) = ejecutar("Mascota eliminada") { repository.eliminarMascota(id) }

    fun aprobar(id: Int) = ejecutar("Solicitud aprobada") { repository.aprobar(id) }

    fun rechazar(id: Int) = ejecutar("Solicitud rechazada") { repository.rechazar(id) }

    // Administrador
    fun registrarRefugio(refugio: NuevoRefugioDto, alTerminar: (Boolean) -> Unit = {}) =
        ejecutar("Refugio registrado", alTerminar) { repository.registrarRefugio(refugio) }

    // Hace la acción y después vuelve a pedir las listas al backend.
    // alTerminar(true) si salió bien, alTerminar(false) si hubo error.
    private fun ejecutar(
        mensajeExito: String?,
        alTerminar: (Boolean) -> Unit = {},
        accion: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, mensaje = null)
            try {
                accion()
                _estado.value = MascotasUiState(
                    mascotas = repository.mascotas(),
                    solicitudes = repository.solicitudes(),
                    refugios = repository.refugios(),
                    mensaje = mensajeExito,
                    actualizado = _estado.value.actualizado + 1
                )
                alTerminar(true)
            } catch (e: ClientRequestException) {
                // El backend contestó con error (por ejemplo "Ese usuario ya existe")
                val texto = try {
                    e.response.bodyAsText()
                } catch (ex: Throwable) {
                    ""
                }
                _estado.value = _estado.value.copy(
                    cargando = false,
                    mensaje = texto.ifBlank { "No se pudo completar la acción" }
                )
                alTerminar(false)
            } catch (e: Throwable) {
                // En la web los errores de red no son Exception, por eso Throwable
                _estado.value = _estado.value.copy(
                    cargando = false,
                    mensaje = "No se pudo conectar con el servidor"
                )
                alTerminar(false)
            }
        }
    }
}