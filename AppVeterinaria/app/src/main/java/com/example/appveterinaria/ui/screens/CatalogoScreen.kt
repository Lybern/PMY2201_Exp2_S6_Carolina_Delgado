package com.example.appveterinaria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.data.model.CategoriaProducto
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.Mascota
import com.example.appveterinaria.data.model.Producto
import com.example.appveterinaria.ui.components.AvisoEstadoAnimado
import com.example.appveterinaria.ui.components.IndicadorProgresoCard
import com.example.appveterinaria.ui.theme.AmberBrand
import com.example.appveterinaria.ui.theme.AmberDeep
import com.example.appveterinaria.ui.theme.BorderWarm
import com.example.appveterinaria.ui.theme.CanvasCream
import com.example.appveterinaria.ui.theme.EmeraldBrand
import com.example.appveterinaria.ui.theme.EmeraldDark
import com.example.appveterinaria.ui.theme.EmeraldTextDark
import com.example.appveterinaria.ui.theme.StoneDark
import com.example.appveterinaria.ui.theme.StoneMuted
import com.example.appveterinaria.ui.theme.SurfaceTabTrack
import com.example.appveterinaria.ui.theme.SurfaceWarmLow
import com.example.appveterinaria.ui.theme.SurfaceWhite
import com.example.appveterinaria.ui.theme.TealBadgeBg
import com.example.appveterinaria.ui.theme.TealBorder
import com.example.appveterinaria.ui.theme.TealBrand
import com.example.appveterinaria.ui.theme.TealSoftBg
import com.example.appveterinaria.ui.theme.TealTextDark
import com.example.appveterinaria.util.clp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    totalClientes: Int,
    totalMascotas: Int,
    totalPedidos: Int,
    ultimoCliente: String,
    clientes: List<Cliente>,
    mascotas: List<Mascota>,
    clienteSeleccionadoId: String?,
    mascotaSeleccionadaId: String?,
    catalogo: List<Producto>,
    carrito: Map<Producto, Int>,
    totalCarrito: Double,
    cantidadCarrito: Int,
    cargando: Boolean,
    mensajeCarga: String,
    mensajeEstado: String,
    esErrorMensaje: Boolean,
    onSeleccionarCliente: (String) -> Unit,
    onSeleccionarMascota: (String) -> Unit,
    onAgregar: (Producto) -> Unit,
    onQuitar: (Producto) -> Unit,
    onVaciar: () -> Unit,
    onConfirmar: () -> Unit,
    onLimpiarMensaje: () -> Unit,
    onIrAPedidos: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuClienteExpandido by remember { mutableStateOf(false) }
    var menuMascotaExpandido by remember { mutableStateOf(false) }
    var categoriaActiva by rememberSaveable { mutableStateOf("TODOS") }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val clienteActual = clientes.find { it.id == clienteSeleccionadoId } ?: clientes.firstOrNull()
    val mascotasDelCliente = remember(mascotas, clienteActual) {
        clienteActual?.let { c -> mascotas.filter { it.dueno.id == c.id } }.orEmpty()
    }
    val mascotaActual = mascotasDelCliente.find { it.id == mascotaSeleccionadaId }
        ?: mascotasDelCliente.firstOrNull()

    val coloresSelector = OutlinedTextFieldDefaults.colors(
        focusedTextColor = StoneDark,
        unfocusedTextColor = StoneDark,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWarmLow,
        focusedBorderColor = EmeraldBrand,
        unfocusedBorderColor = BorderWarm,
        focusedLabelColor = EmeraldTextDark,
        unfocusedLabelColor = StoneMuted
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(450)),
        exit = fadeOut(animationSpec = tween(300)),
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasCream),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Productos y Servicios",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = "Selecciona el cliente, su mascota y los servicios para crear un pedido.",
                    fontSize = 12.sp,
                    color = StoneMuted
                )
            }

            // Tarjeta de selección explícita de Cliente y Mascota (ExposedDropdownMenuBox)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ASIGNACIÓN DEL PEDIDO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )

                        // Selector de Cliente
                        ExposedDropdownMenuBox(
                            expanded = menuClienteExpandido,
                            onExpandedChange = { menuClienteExpandido = it }
                        ) {
                            OutlinedTextField(
                                value = clienteActual?.nombre ?: "Sin clientes registrados",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Cliente") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Seleccionar cliente",
                                        tint = EmeraldBrand
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuClienteExpandido)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                shape = RoundedCornerShape(14.dp),
                                colors = coloresSelector
                            )

                            ExposedDropdownMenu(
                                expanded = menuClienteExpandido,
                                onDismissRequest = { menuClienteExpandido = false }
                            ) {
                                clientes.forEach { cliente ->
                                    val cantMascotas = mascotas.count { it.dueno.id == cliente.id }
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = cliente.nombre,
                                                    fontWeight = FontWeight.Bold,
                                                    color = StoneDark
                                                )
                                                Text(
                                                    text = "${cliente.correo} · $cantMascotas mascota(s)",
                                                    fontSize = 11.sp,
                                                    color = StoneMuted
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSeleccionarCliente(cliente.id)
                                            menuClienteExpandido = false
                                        }
                                    )
                                }
                            }
                        }

                        // Selector de Mascota del cliente elegido
                        ExposedDropdownMenuBox(
                            expanded = menuMascotaExpandido,
                            onExpandedChange = {
                                if (mascotasDelCliente.isNotEmpty()) {
                                    menuMascotaExpandido = it
                                }
                            }
                        ) {
                            OutlinedTextField(
                                value = mascotaActual?.let { "${it.nombre} (${it.especie} · ${it.raza})" }
                                    ?: "Sin mascotas registradas para este cliente",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Mascota del cliente") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Seleccionar mascota",
                                        tint = AmberDeep
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuMascotaExpandido)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                shape = RoundedCornerShape(14.dp),
                                colors = coloresSelector
                            )

                            ExposedDropdownMenu(
                                expanded = menuMascotaExpandido,
                                onDismissRequest = { menuMascotaExpandido = false }
                            ) {
                                mascotasDelCliente.forEach { mascota ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${mascota.nombre} · ${mascota.especie} (${mascota.edad} años)",
                                                fontWeight = FontWeight.SemiBold,
                                                color = StoneDark
                                            )
                                        },
                                        onClick = {
                                            onSeleccionarMascota(mascota.id)
                                            menuMascotaExpandido = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Carrito / Orden actual
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TealBorder, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TealSoftBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ORDEN ACTUAL ($cantidadCarrito ítems)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TealTextDark
                        )
                        Text(
                            text = "Total (IVA 19% incluido): ${totalCarrito.clp()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        if (clienteActual != null) {
                            Text(
                                text = "Para: ${clienteActual.nombre}" +
                                    (mascotaActual?.let { " · Mascota: ${it.nombre}" } ?: ""),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldTextDark
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (!cargando && cantidadCarrito > 0) {
                                            Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand))
                                        } else {
                                            Brush.horizontalGradient(listOf(BorderWarm, BorderWarm))
                                        }
                                    )
                                    .clickable(enabled = !cargando && cantidadCarrito > 0) { onConfirmar() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (cargando) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = "Procesando...",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "+ Confirmar Pedido",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (cantidadCarrito > 0) Color.White else StoneMuted
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onVaciar,
                                enabled = cantidadCarrito > 0 && !cargando,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "Vaciar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StoneDark
                                )
                            }
                        }
                    }
                }
            }

            item {
                IndicadorProgresoCard(
                    cargando = cargando,
                    mensajeCarga = mensajeCarga
                )
            }

            item {
                AvisoEstadoAnimado(
                    mensaje = mensajeEstado,
                    esError = esErrorMensaje,
                    onCerrar = onLimpiarMensaje,
                    textoAccion = if (!esErrorMensaje && mensajeEstado.startsWith("Pedido")) {
                        "Ver seguimiento de Pedidos →"
                    } else {
                        null
                    },
                    onAccion = onIrAPedidos
                )
            }

            // Chips de filtro por categoría
            item {
                val opcionesCategoria = listOf("TODOS" to "Todos") +
                    CategoriaProducto.entries.map { it.name to it.titulo }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    opcionesCategoria.forEach { (clave, titulo) ->
                        val activa = categoriaActiva == clave
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (activa) StoneDark else SurfaceTabTrack)
                                .border(1.dp, BorderWarm, RoundedCornerShape(50))
                                .clickable { categoriaActiva = clave }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = titulo,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activa) SurfaceWhite else StoneMuted
                            )
                        }
                    }
                }
            }

            // Catálogo con transición suave Crossfade al cambiar de categoría
            item {
                Crossfade(
                    targetState = categoriaActiva,
                    animationSpec = tween(durationMillis = 280),
                    label = "crossfadeCategoria"
                ) { filtro ->
                    val filtrados = if (filtro == "TODOS") {
                        catalogo
                    } else {
                        catalogo.filter { it.categoria.name == filtro }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filtrados.forEach { producto ->
                            ProductoItem(
                                producto = producto,
                                cantidad = carrito[producto] ?: 0,
                                onAgregar = { onAgregar(producto) },
                                onQuitar = { onQuitar(producto) }
                            )
                        }
                    }
                }
            }

            item {
                ResumenSistemaCard(
                    totalClientes = totalClientes,
                    totalMascotas = totalMascotas,
                    totalPedidos = totalPedidos,
                    ultimoCliente = ultimoCliente
                )
            }
        }
    }
}

@Composable
fun ProductoItem(
    producto: Producto,
    cantidad: Int,
    onAgregar: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .background(TealBadgeBg, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = producto.categoria.titulo.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TealTextDark
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = producto.nombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = producto.precio.clp(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberDeep
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (cantidad > 0) {
                    OutlinedButton(
                        onClick = onQuitar,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("-", fontWeight = FontWeight.ExtraBold, color = StoneDark)
                    }
                    Text(
                        text = "x$cantidad",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberBrand
                    )
                }
                Button(
                    onClick = onAgregar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Agregar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
