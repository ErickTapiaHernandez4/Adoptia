package com.example.adoptia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.adoptia.data.remote.MascotaDto
import com.example.adoptia.domain.model.SesionUsuario
import com.example.adoptia.ui.theme.Celeste
import com.example.adoptia.ui.theme.ColorAprobada
import com.example.adoptia.ui.theme.ColorPendiente
import com.example.adoptia.ui.theme.ColorRechazada
import com.example.adoptia.ui.theme.Lavanda
import com.example.adoptia.ui.theme.MoradoMedio
import com.example.adoptia.ui.theme.MoradoOscuro
import com.example.adoptia.ui.theme.RosaChicle
import com.example.adoptia.ui.theme.RosaPalo
import com.example.adoptia.ui.viewmodel.MascotaViewModel
import com.example.adoptia.ui.viewmodel.MascotasUiState

// ======================= ADMINISTRADOR =======================
@Composable
fun AdministradorScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }

    PlantillaRol("Panel de Administrador", sesion, vm, onCerrarSesion, onOpenSensor) { estado ->
        // Resumen en tarjetitas de colores
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDato("Mascotas", estado.mascotas.size.toString(), RosaPalo, Modifier.weight(1f))
            TarjetaDato("Solicitudes", estado.solicitudes.size.toString(), Celeste, Modifier.weight(1f))
            TarjetaDato(
                "Pendientes",
                estado.solicitudes.count { it.estado == "PENDIENTE" }.toString(),
                RosaChicle,
                Modifier.weight(1f)
            )
        }

        TituloSeccion("Solicitudes de adopción")
        if (estado.solicitudes.isEmpty()) {
            MensajeVacio("No hay solicitudes por ahora")
        }
        estado.solicitudes.forEach { s ->
            TarjetaItem(
                titulo = s.mascota,
                subtitulo = "Solicitada por ${s.cliente}",
                detalle = "Solicitud #${s.id}",
                estado = s.estado
            ) {
                if (s.estado == "PENDIENTE") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.aprobar(s.id) }) { Text("Aprobar") }
                        OutlinedButton(onClick = { vm.rechazar(s.id) }) {
                            Text("Rechazar", color = MoradoOscuro)
                        }
                    }
                }
            }
        }
    }
}

// ======================= CLIENTE =======================
@Composable
fun ClienteScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }

    PlantillaRol("Adoptar una mascota", sesion, vm, onCerrarSesion, onOpenSensor) { estado ->
        TituloSeccion("Mascotas disponibles")
        if (estado.mascotas.isEmpty()) {
            MensajeVacio("No hay mascotas por ahora")
        }
        estado.mascotas.forEach { m ->
            val yaPedida = estado.solicitudes.any {
                it.mascotaId == m.id && it.cliente == sesion.nombre
            }
            TarjetaItem(
                titulo = m.nombre,
                subtitulo = "${m.tipo} · ${m.edad}",
                detalle = "Refugio: ${m.refugio}",
                colorAvatar = Celeste
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { vm.adoptar(m.id, sesion.nombre) },
                    enabled = !yaPedida,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (yaPedida) "Solicitud enviada" else "Adoptar")
                }
            }
        }

        TituloSeccion("Mis solicitudes")
        val mias = estado.solicitudes.filter { it.cliente == sesion.nombre }
        if (mias.isEmpty()) {
            MensajeVacio("Todavía no has pedido ninguna")
        }
        mias.forEach { s ->
            TarjetaItem(
                titulo = s.mascota,
                subtitulo = "Tu solicitud #${s.id}",
                estado = s.estado,
                colorAvatar = RosaChicle
            )
        }
    }
}

// ======================= REFUGIO =======================
@Composable
fun RefugioScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }

    PlantillaRol("Panel de Refugio", sesion, vm, onCerrarSesion, onOpenSensor) { estado ->
        TituloSeccion("Registrar mascota")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tipo,
                    onValueChange = { tipo = it },
                    label = { Text("Tipo (Perro, Gato...)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = edad,
                    onValueChange = { edad = it },
                    label = { Text("Edad") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (nombre.isNotBlank() && tipo.isNotBlank() && edad.isNotBlank()) {
                            vm.agregarMascota(
                                MascotaDto(
                                    nombre = nombre.trim(),
                                    tipo = tipo.trim(),
                                    edad = edad.trim(),
                                    refugio = sesion.nombre
                                )
                            )
                            nombre = ""
                            tipo = ""
                            edad = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar mascota")
                }
            }
        }

        val misMascotas = estado.mascotas.filter { it.refugio == sesion.nombre }
        TituloSeccion("Mis mascotas (${misMascotas.size})")
        if (misMascotas.isEmpty()) {
            MensajeVacio("Todavía no registras mascotas")
        }
        misMascotas.forEach { m ->
            TarjetaItem(
                titulo = m.nombre,
                subtitulo = "${m.tipo} · ${m.edad}",
                colorAvatar = Celeste
            )
        }

        TituloSeccion("Solicitudes recibidas")
        val ids = misMascotas.map { it.id }
        val recibidas = estado.solicitudes.filter { it.mascotaId in ids }
        if (recibidas.isEmpty()) {
            MensajeVacio("No hay solicitudes")
        }
        recibidas.forEach { s ->
            TarjetaItem(
                titulo = s.mascota,
                subtitulo = "Solicitada por ${s.cliente}",
                estado = s.estado
            )
        }
    }
}

// ======================= PLANTILLA COMÚN =======================
@Composable
private fun PlantillaRol(
    titulo: String,
    sesion: SesionUsuario,
    vm: MascotaViewModel,
    onCerrarSesion: () -> Unit,
    onOpenSensor: () -> Unit,
    contenido: @Composable (MascotasUiState) -> Unit
) {
    val estado by vm.estado.collectAsState()

    LaunchedEffect(Unit) { vm.cargar() }

    Scaffold { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            // En la web la pantalla es ancha: el contenido se queda centrado con un ancho máximo
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Encabezado(titulo, sesion, onCerrarSesion)

                if (estado.cargando) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        color = Lavanda,
                        trackColor = RosaPalo
                    )
                }

                val mensaje = estado.mensaje
                if (mensaje != null) {
                    Surface(
                        color = Celeste.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Text(
                            text = mensaje,
                            color = MoradoOscuro,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                FilledTonalButton(
                    onClick = onOpenSensor,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Celeste,
                        contentColor = MoradoOscuro
                    )
                ) {
                    Text("Ver sensor acelerómetro")
                }
                Spacer(modifier = Modifier.height(16.dp))

                contenido(estado)

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// Tarjeta de arriba con degradado rosa → lavanda → celeste
@Composable
private fun Encabezado(titulo: String, sesion: SesionUsuario, onCerrarSesion: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(RosaChicle, Lavanda, Celeste)))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(texto = sesion.nombre, fondo = Color.White, tamano = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${sesion.nombre}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoradoOscuro
                    )
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoradoOscuro
                    )
                }
                TextButton(onClick = onCerrarSesion) {
                    Text("Cerrar sesión", color = MoradoOscuro)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Etiqueta(
                texto = sesion.rol.name,
                fondo = Color.White.copy(alpha = 0.7f),
                colorTexto = MoradoOscuro
            )
        }
    }
}

// Círculo con la primera letra del nombre
@Composable
private fun Avatar(texto: String, fondo: Color, tamano: Dp = 44.dp) {
    Box(
        modifier = Modifier.size(tamano).clip(CircleShape).background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto.trim().take(1).uppercase().ifEmpty { "?" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MoradoOscuro
        )
    }
}

// Etiqueta redondita (rol, estado de la solicitud)
@Composable
private fun Etiqueta(texto: String, fondo: Color, colorTexto: Color) {
    Text(
        text = texto,
        color = colorTexto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

// Estado con su color: pendiente (ámbar), aprobada (verde), rechazada (rojo)
@Composable
private fun EtiquetaEstado(estado: String) {
    val color = when (estado) {
        "APROBADA" -> ColorAprobada
        "RECHAZADA" -> ColorRechazada
        else -> ColorPendiente
    }
    Etiqueta(
        texto = estado.lowercase().replaceFirstChar { it.uppercase() },
        fondo = color.copy(alpha = 0.15f),
        colorTexto = color
    )
}

// Tarjetita de color con un número grande (resumen)
@Composable
private fun TarjetaDato(titulo: String, valor: String, fondo: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fondo)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                color = MoradoOscuro
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium,
                color = MoradoOscuro
            )
        }
    }
}

// Título de sección con una rayita lavanda a la izquierda
@Composable
private fun TituloSeccion(texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 6.dp, height = 22.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Lavanda)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = texto, style = MaterialTheme.typography.titleMedium, color = MoradoOscuro)
    }
}

@Composable
private fun MensajeVacio(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MoradoMedio,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

// Tarjeta blanca para una mascota o una solicitud
@Composable
private fun TarjetaItem(
    titulo: String,
    subtitulo: String,
    detalle: String? = null,
    estado: String? = null,
    colorAvatar: Color = RosaPalo,
    acciones: @Composable () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(texto = titulo, fondo = colorAvatar)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MoradoOscuro)
                    Text(text = subtitulo, style = MaterialTheme.typography.bodyMedium, color = MoradoMedio)
                    if (detalle != null) {
                        Text(text = detalle, style = MaterialTheme.typography.bodySmall, color = MoradoMedio)
                    }
                }
                if (estado != null) {
                    EtiquetaEstado(estado)
                }
            }
            acciones()
        }
    }
}