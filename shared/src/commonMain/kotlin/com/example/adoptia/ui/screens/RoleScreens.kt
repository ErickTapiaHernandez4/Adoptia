package com.example.adoptia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.adoptia.data.remote.MascotaDto
import com.example.adoptia.data.remote.NuevoRefugioDto
import com.example.adoptia.data.remote.RefugioDto
import com.example.adoptia.data.remote.SolicitudDto
import com.example.adoptia.domain.model.SesionUsuario
import com.example.adoptia.foto.rememberSelectorFoto
import com.example.adoptia.notificaciones.Aviso
import com.example.adoptia.notificaciones.VigilanteCliente
import com.example.adoptia.notificaciones.mostrarNotificacion
import com.example.adoptia.notificaciones.pedirPermisoNotificaciones
import com.example.adoptia.ui.components.FotoMascota
import com.example.adoptia.ui.components.bytesABase64
import com.example.adoptia.ui.components.bytesAImagen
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
// Solo registra refugios con sus datos de contacto.
@Composable
fun AdministradorScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }
    var nombre by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }

    // null = sin botón del acelerómetro (solo lo ve el cliente)
    PlantillaRol("Panel de Administrador", sesion, vm, onCerrarSesion, null) { estado ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDato("Refugios", estado.refugios.size.toString(), RosaPalo, Modifier.weight(1f))
            TarjetaDato("Mascotas", estado.mascotas.size.toString(), Celeste, Modifier.weight(1f))
            TarjetaDato(
                "Adopciones",
                estado.solicitudes.count { it.estado == "APROBADA" }.toString(),
                RosaChicle,
                Modifier.weight(1f)
            )
        }

        TituloSeccion("Registrar refugio")
        TarjetaBlanca {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del refugio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario para iniciar sesión") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña (mínimo 6 caracteres)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    vm.registrarRefugio(
                        NuevoRefugioDto(
                            usuario = usuario.trim(),
                            password = password,
                            nombre = nombre.trim(),
                            telefono = telefono.trim(),
                            correo = correo.trim(),
                            direccion = direccion.trim()
                        )
                    ) { exito ->
                        // Si se registró, se limpia el formulario
                        if (exito) {
                            nombre = ""
                            usuario = ""
                            password = ""
                            telefono = ""
                            correo = ""
                            direccion = ""
                        }
                    }
                },
                enabled = nombre.isNotBlank() && usuario.isNotBlank() && password.isNotBlank() && !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar refugio")
            }
        }

        TituloSeccion("Refugios registrados (${estado.refugios.size})")
        if (estado.refugios.isEmpty()) {
            MensajeVacio("Todavía no hay refugios registrados")
        }
        estado.refugios.forEach { r ->
            val total = estado.mascotas.count { it.refugio == r.nombre }
            TarjetaItem(
                titulo = r.nombre,
                subtitulo = "Usuario: ${r.usuario} · $total mascotas",
                colorAvatar = Lavanda
            ) {
                DatosContacto(r)
            }
        }
    }
}

// ======================= CLIENTE (marketplace) =======================
@Composable
fun ClienteScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }
    var busqueda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Todos") }
    var pestana by remember { mutableStateOf(0) }            // 0 = Explorar, 1 = Mis solicitudes
    var seleccionada by remember { mutableStateOf<MascotaDto?>(null) }

    // ---- Notificaciones: aprobación/rechazo y mascotas nuevas ----
    val estadoVm by vm.estado.collectAsState()
    val vigilante = remember(sesion.nombre) { VigilanteCliente(sesion.nombre) }
    var aviso by remember { mutableStateOf<Aviso?>(null) }

    // Pide permiso y revisa el backend cada 20 segundos
    LaunchedEffect(Unit) {
        pedirPermisoNotificaciones()
        while (true) {
            delay(20_000)
            vm.refrescar()
        }
    }

    // Cada vez que llegan datos nuevos, compara y avisa
    LaunchedEffect(estadoVm.actualizado) {
        if (estadoVm.actualizado > 0) {
            vigilante.revisar(estadoVm).forEach { nuevo ->
                mostrarNotificacion("${nuevo.emoji} ${nuevo.titulo}", nuevo.mensaje)
                aviso = nuevo
            }
        }
    }

    // El aviso dentro de la app se quita solo después de 8 segundos
    LaunchedEffect(aviso) {
        if (aviso != null) {
            delay(8_000)
            aviso = null
        }
    }

    // El cliente SÍ ve el botón del acelerómetro
    PlantillaRol(
        "Encuentra a tu nuevo mejor amigo",
        sesion,
        vm,
        onCerrarSesion,
        onOpenSensor,
        anchoMaximo = 1100.dp
    ) { estado ->
        val mias = estado.solicitudes.filter { it.cliente == sesion.nombre }

        // Aviso llamativo dentro de la app (también llega como notificación)
        val avisoActual = aviso
        if (avisoActual != null) {
            TarjetaAviso(avisoActual) { aviso = null }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip("Explorar", pestana == 0) { pestana = 0 }
            Chip("Mis solicitudes (${mias.size})", pestana == 1) { pestana = 1 }
        }

        if (pestana == 0) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por nombre, tipo o refugio") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Perros", "Gatos", "Otros").forEach { c ->
                    Chip(c, categoria == c) { categoria = c }
                }
            }

            val texto = busqueda.trim().lowercase()
            val visibles = estado.mascotas.filter { m ->
                (categoria == "Todos" || categoriaDe(m.tipo) == categoria) &&
                        (texto.isEmpty() ||
                                m.nombre.lowercase().contains(texto) ||
                                m.tipo.lowercase().contains(texto) ||
                                m.refugio.lowercase().contains(texto))
            }

            TituloSeccion("Mascotas en adopción (${visibles.size})")
            if (visibles.isEmpty()) {
                MensajeVacio("No encontramos mascotas con ese filtro")
            }
            Cuadricula(visibles) { m, modifier ->
                val etiqueta = when {
                    esAdoptada(m, estado.solicitudes) -> "Adoptada"
                    mias.any { it.mascotaId == m.id } -> "Solicitada"
                    else -> null
                }
                TarjetaMarketplace(m, etiqueta, modifier) { seleccionada = m }
            }
        } else {
            TituloSeccion("Mis solicitudes")
            if (mias.isEmpty()) {
                MensajeVacio("Todavía no has pedido ninguna. Ve a Explorar y elige una mascota.")
            }
            mias.forEach { s ->
                val m = estado.mascotas.find { it.id == s.mascotaId }
                TarjetaItem(
                    titulo = s.mascota,
                    subtitulo = if (m != null) "${m.tipo} · ${m.refugio}" else "Solicitud #${s.id}",
                    estado = s.estado,
                    usarFoto = true,
                    foto = m?.foto
                )
            }
        }

        // Ventana con el detalle de la mascota (como una publicación del marketplace)
        val actual = seleccionada
        if (actual != null) {
            DetalleMascota(
                m = actual,
                refugio = estado.refugios.find { it.nombre == actual.refugio },
                yaPedida = mias.any { it.mascotaId == actual.id },
                adoptada = esAdoptada(actual, estado.solicitudes),
                onAdoptar = { vm.adoptar(actual.id, sesion.nombre) },
                onCerrar = { seleccionada = null }
            )
        }
    }
}

// ======================= REFUGIO =======================
// Publica mascotas con foto y aprueba o rechaza las adopciones.
@Composable
fun RefugioScreen(sesion: SesionUsuario, onCerrarSesion: () -> Unit, onOpenSensor: () -> Unit) {
    val vm = remember { MascotaViewModel() }
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fotoBytes by remember { mutableStateOf<ByteArray?>(null) }
    val vistaPrevia = remember(fotoBytes) { fotoBytes?.let { bytesAImagen(it) } }
    val elegirFoto = rememberSelectorFoto { bytes -> fotoBytes = bytes }
    var aEliminar by remember { mutableStateOf<MascotaDto?>(null) }

    // null = sin botón del acelerómetro (solo lo ve el cliente)
    PlantillaRol(
        "Panel de Refugio",
        sesion,
        vm,
        onCerrarSesion,
        null,
        anchoMaximo = 1000.dp
    ) { estado ->
        val misMascotas = estado.mascotas.filter { it.refugio == sesion.nombre }
        val ids = misMascotas.map { it.id }
        val recibidas = estado.solicitudes.filter { it.mascotaId in ids }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDato("Mis mascotas", misMascotas.size.toString(), RosaPalo, Modifier.weight(1f))
            TarjetaDato(
                "Por revisar",
                recibidas.count { it.estado == "PENDIENTE" }.toString(),
                RosaChicle,
                Modifier.weight(1f)
            )
            TarjetaDato(
                "Adoptadas",
                recibidas.count { it.estado == "APROBADA" }.toString(),
                Celeste,
                Modifier.weight(1f)
            )
        }

        // ---- Solicitudes: el refugio es el único que aprueba o rechaza ----
        TituloSeccion("Solicitudes de adopción")
        if (recibidas.isEmpty()) {
            MensajeVacio("Todavía no te llegan solicitudes")
        }
        recibidas.sortedBy { if (it.estado == "PENDIENTE") 0 else 1 }.forEach { s ->
            val mascota = misMascotas.find { it.id == s.mascotaId }
            TarjetaItem(
                titulo = s.mascota,
                subtitulo = "${s.cliente} quiere adoptarla",
                detalle = "Solicitud #${s.id}",
                estado = s.estado,
                usarFoto = true,
                foto = mascota?.foto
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

        // ---- Publicar mascota con foto ----
        TituloSeccion("Publicar mascota")
        TarjetaBlanca {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RosaPalo)
                    .border(1.dp, Lavanda, RoundedCornerShape(16.dp))
                    .clickable { elegirFoto() },
                contentAlignment = Alignment.Center
            ) {
                val imagen = vistaPrevia
                if (imagen != null) {
                    Image(
                        bitmap = imagen,
                        contentDescription = "Foto elegida",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+", style = MaterialTheme.typography.displayMedium, color = MoradoOscuro)
                        Text("Toca para elegir una foto", color = MoradoMedio)
                    }
                }
            }
            if (vistaPrevia != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { elegirFoto() }) { Text("Cambiar foto", color = MoradoOscuro) }
                    TextButton(onClick = { fotoBytes = null }) { Text("Quitar foto", color = MoradoOscuro) }
                }
            }
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text("Tipo (Perro, Gato...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = edad,
                onValueChange = { edad = it },
                label = { Text("Edad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (carácter, vacunas, tamaño...)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    vm.agregarMascota(
                        MascotaDto(
                            nombre = nombre.trim(),
                            tipo = tipo.trim(),
                            edad = edad.trim(),
                            refugio = sesion.nombre,
                            descripcion = descripcion.trim(),
                            foto = fotoBytes?.let { bytesABase64(it) }
                        )
                    ) { exito ->
                        // Si se publicó, se limpia el formulario
                        if (exito) {
                            nombre = ""
                            tipo = ""
                            edad = ""
                            descripcion = ""
                            fotoBytes = null
                        }
                    }
                },
                enabled = nombre.isNotBlank() && tipo.isNotBlank() && edad.isNotBlank() && !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Publicar mascota")
            }
        }

        // ---- Mis mascotas (como las ve el cliente) ----
        TituloSeccion("Mis mascotas (${misMascotas.size})")
        if (misMascotas.isEmpty()) {
            MensajeVacio("Todavía no publicas mascotas")
        }
        Cuadricula(misMascotas) { m, modifier ->
            Column(modifier = modifier) {
                TarjetaMarketplace(
                    m = m,
                    etiqueta = if (esAdoptada(m, estado.solicitudes)) "Adoptada" else null,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = null
                )
                TextButton(onClick = { aEliminar = m }, modifier = Modifier.fillMaxWidth()) {
                    Text("Eliminar", color = ColorRechazada)
                }
            }
        }

        // Ventana para confirmar antes de borrar
        val porBorrar = aEliminar
        if (porBorrar != null) {
            AlertDialog(
                onDismissRequest = { aEliminar = null },
                title = { Text("¿Eliminar a ${porBorrar.nombre}?") },
                text = { Text("También se borrarán sus solicitudes de adopción. No se puede deshacer.") },
                confirmButton = {
                    TextButton(onClick = {
                        vm.eliminarMascota(porBorrar.id)
                        aEliminar = null
                    }) {
                        Text("Eliminar", color = ColorRechazada)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { aEliminar = null }) {
                        Text("Cancelar", color = MoradoOscuro)
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

// Tarjeta con degradado para los avisos (aprobada, rechazada, mascota nueva)
@Composable
private fun TarjetaAviso(aviso: Aviso, onCerrar: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Celeste, Lavanda, RosaChicle)))
            .clickable(onClick = onCerrar)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = aviso.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MoradoOscuro
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = aviso.mensaje, style = MaterialTheme.typography.bodyMedium, color = MoradoOscuro)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Toca para cerrar", style = MaterialTheme.typography.labelSmall, color = MoradoMedio)
        }
    }
}

// ======================= FUNCIONES DE APOYO =======================
private fun esAdoptada(m: MascotaDto, solicitudes: List<SolicitudDto>): Boolean =
    solicitudes.any { it.mascotaId == m.id && it.estado == "APROBADA" }

private fun categoriaDe(tipo: String): String {
    val t = tipo.trim().lowercase()
    return when {
        t.startsWith("perr") -> "Perros"
        t.startsWith("gat") -> "Gatos"
        else -> "Otros"
    }
}

// ======================= PLANTILLA COMÚN =======================
@Composable
private fun PlantillaRol(
    titulo: String,
    sesion: SesionUsuario,
    vm: MascotaViewModel,
    onCerrarSesion: () -> Unit,
    onOpenSensor: (() -> Unit)?,       // null = no se muestra el botón del sensor
    anchoMaximo: Dp = 760.dp,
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
                    .widthIn(max = anchoMaximo)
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
                // El acelerómetro solo lo ve el cliente
                if (onOpenSensor != null) {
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
                }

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

// Etiqueta redondita (rol, estado, "Adoptada")
@Composable
private fun Etiqueta(texto: String, fondo: Color, colorTexto: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = colorTexto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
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

// Botoncito redondo para filtros y pestañas
@Composable
private fun Chip(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(50)
    Text(
        text = texto,
        style = MaterialTheme.typography.labelLarge,
        color = MoradoOscuro,
        modifier = Modifier
            .clip(forma)
            .background(if (seleccionado) Lavanda else Color.White)
            .border(1.dp, Lavanda, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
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

// Tarjeta blanca para formularios
@Composable
private fun TarjetaBlanca(contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenido
        )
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

// Teléfono, correo y dirección de un refugio
@Composable
private fun DatosContacto(r: RefugioDto) {
    Spacer(modifier = Modifier.height(8.dp))
    if (r.telefono.isNotBlank()) LineaDato("Teléfono", r.telefono)
    if (r.correo.isNotBlank()) LineaDato("Correo", r.correo)
    if (r.direccion.isNotBlank()) LineaDato("Dirección", r.direccion)
}

@Composable
private fun LineaDato(etiqueta: String, valor: String) {
    Row {
        Text(
            text = "$etiqueta: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MoradoOscuro
        )
        Text(text = valor, style = MaterialTheme.typography.bodyMedium, color = MoradoMedio)
    }
}

// Tarjeta blanca para una solicitud o un refugio (en lista)
@Composable
private fun TarjetaItem(
    titulo: String,
    subtitulo: String,
    detalle: String? = null,
    estado: String? = null,
    colorAvatar: Color = RosaPalo,
    usarFoto: Boolean = false,       // true = foto de la mascota en lugar del círculo
    foto: String? = null,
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
                if (usarFoto) {
                    FotoMascota(
                        fotoBase64 = foto,
                        nombre = titulo,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Avatar(texto = titulo, fondo = colorAvatar)
                }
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

// Cuadrícula de mascotas: 2 columnas en celular, 3 o 4 en pantallas anchas (web)
@Composable
private fun Cuadricula(
    mascotas: List<MascotaDto>,
    tarjeta: @Composable (MascotaDto, Modifier) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columnas = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            mascotas.chunked(columnas).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    fila.forEach { m ->
                        key(m.id) {
                            tarjeta(m, Modifier.weight(1f))
                        }
                    }
                    // Espacios vacíos para que la última fila no se estire
                    repeat(columnas - fila.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// Tarjeta estilo marketplace: foto grande, nombre, tipo · edad y refugio
@Composable
private fun TarjetaMarketplace(
    m: MascotaDto,
    etiqueta: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier) {
            Box {
                FotoMascota(
                    fotoBase64 = m.foto,
                    nombre = m.nombre,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
                if (etiqueta != null) {
                    Etiqueta(
                        texto = etiqueta,
                        fondo = Color.White.copy(alpha = 0.9f),
                        colorTexto = if (etiqueta == "Adoptada") ColorAprobada else MoradoOscuro,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = m.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MoradoOscuro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${m.tipo} · ${m.edad}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoradoMedio,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = m.refugio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoradoMedio,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Ventana con la publicación completa: foto, descripción y contacto del refugio
@Composable
private fun DetalleMascota(
    m: MascotaDto,
    refugio: RefugioDto?,
    yaPedida: Boolean,
    adoptada: Boolean,
    onAdoptar: () -> Unit,
    onCerrar: () -> Unit
) {
    Dialog(onDismissRequest = onCerrar) {
        Card(
            modifier = Modifier.widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                FotoMascota(
                    fotoBase64 = m.foto,
                    nombre = m.nombre,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = m.nombre, style = MaterialTheme.typography.headlineMedium, color = MoradoOscuro)
                    Text(
                        text = "${m.tipo} · ${m.edad}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MoradoMedio
                    )
                    if (adoptada) {
                        Etiqueta(
                            texto = "Ya fue adoptada",
                            fondo = ColorAprobada.copy(alpha = 0.15f),
                            colorTexto = ColorAprobada
                        )
                    }
                    if (m.descripcion.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = m.descripcion, style = MaterialTheme.typography.bodyLarge, color = MoradoOscuro)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Publicado por", style = MaterialTheme.typography.labelLarge, color = MoradoMedio)
                    Text(text = m.refugio, style = MaterialTheme.typography.titleMedium, color = MoradoOscuro)
                    if (refugio != null) {
                        DatosContacto(refugio)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onAdoptar,
                        enabled = !yaPedida && !adoptada,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when {
                                adoptada -> "Ya fue adoptada"
                                yaPedida -> "Solicitud enviada"
                                else -> "Quiero adoptar"
                            }
                        )
                    }
                    TextButton(onClick = onCerrar, modifier = Modifier.fillMaxWidth()) {
                        Text("Cerrar", color = MoradoOscuro)
                    }
                }
            }
        }
    }
}