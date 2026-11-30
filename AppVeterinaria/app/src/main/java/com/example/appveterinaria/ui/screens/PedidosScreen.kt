package com.example.appveterinaria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.appveterinaria.data.model.EstadoPedido
import com.example.appveterinaria.data.model.Pedido
import com.example.appveterinaria.ui.components.AvisoEstadoAnimado
import com.example.appveterinaria.ui.components.IndicadorProgresoCard
import com.example.appveterinaria.ui.theme.AmberBorder
import com.example.appveterinaria.ui.theme.AmberSoftBg
import com.example.appveterinaria.ui.theme.AmberTextDark
import com.example.appveterinaria.ui.theme.BorderWarm
import com.example.appveterinaria.ui.theme.CanvasCream
import com.example.appveterinaria.ui.theme.EmeraldBrand
import com.example.appveterinaria.ui.theme.EmeraldMintBg
import com.example.appveterinaria.ui.theme.EmeraldSoftBg
import com.example.appveterinaria.ui.theme.EmeraldTextDark
import com.example.appveterinaria.ui.theme.StoneDark
import com.example.appveterinaria.ui.theme.StoneMuted
import com.example.appveterinaria.ui.theme.SurfaceTabTrack
import com.example.appveterinaria.ui.theme.SurfaceWarmLow
import com.example.appveterinaria.ui.theme.SurfaceWhite
import com.example.appveterinaria.ui.theme.TealBorder
import com.example.appveterinaria.ui.theme.TealBrand
import com.example.appveterinaria.ui.theme.TealCyan
import com.example.appveterinaria.ui.theme.TealLight
import com.example.appveterinaria.ui.theme.TealSoftBg
import com.example.appveterinaria.ui.theme.TealTextDark
import com.example.appveterinaria.util.clp

@Composable
fun PedidosScreen(
    pedidos: List<Pedido>,
    cargando: Boolean,
    mensajeCarga: String,
    mensajeEstado: String,
    esErrorMensaje: Boolean,
    onAvanzarEstado: (String) -> Unit,
    onNuevoPedidoParaCliente: (String) -> Unit,
    onLimpiarMensaje: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filtro by rememberSaveable { mutableStateOf("TODOS") }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Gestión de Pedidos",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = "Toca una tarjeta para desplegar el detalle o usa el menú contextual para avanzar etapas.",
                    fontSize = 12.sp,
                    color = StoneMuted
                )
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
                    onCerrar = onLimpiarMensaje
                )
            }

            // Pestañas de filtro con Crossfade
            item {
                val enCurso = pedidos.count { it.estado != EstadoPedido.COMPLETADO }
                val completados = pedidos.count { it.estado == EstadoPedido.COMPLETADO }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "TODOS" to "Todos (${pedidos.size})",
                        "ACTIVOS" to "En curso ($enCurso)",
                        "COMPLETADOS" to "Listos ($completados)"
                    ).forEach { (clave, etiqueta) ->
                        val activo = filtro == clave
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activo) StoneDark else Color.Transparent)
                                .clickable { filtro = clave }
                                .padding(vertical = 9.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = etiqueta,
                                fontSize = 11.sp,
                                fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (activo) SurfaceWhite else StoneMuted
                            )
                        }
                    }
                }
            }

            item {
                Crossfade(
                    targetState = filtro,
                    animationSpec = tween(durationMillis = 300),
                    label = "crossfadePedidos"
                ) { estadoFiltro ->
                    val listaFiltrada = when (estadoFiltro) {
                        "ACTIVOS" -> pedidos.filter { it.estado != EstadoPedido.COMPLETADO }
                        "COMPLETADOS" -> pedidos.filter { it.estado == EstadoPedido.COMPLETADO }
                        else -> pedidos
                    }

                    if (listaFiltrada.isEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                        ) {
                            Text(
                                text = "No hay pedidos en esta categoría.",
                                fontSize = 13.sp,
                                color = StoneMuted,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            listaFiltrada.forEach { pedido ->
                                PedidoExpandibleCard(
                                    pedido = pedido,
                                    cargando = cargando,
                                    onAvanzarEstado = { onAvanzarEstado(pedido.id) },
                                    onNuevoPedido = { onNuevoPedidoParaCliente(pedido.cliente.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PedidoExpandibleCard(
    pedido: Pedido,
    cargando: Boolean,
    onAvanzarEstado: () -> Unit,
    onNuevoPedido: () -> Unit
) {
    var expandido by rememberSaveable(pedido.id) { mutableStateOf(false) }
    var menuFilaExpandido by remember { mutableStateOf(false) }

    val avanceAnimado by animateFloatAsState(
        targetValue = pedido.progreso,
        animationSpec = tween(durationMillis = 450),
        label = "avancePedido_${pedido.id}"
    )

    val completado = pedido.estado == EstadoPedido.COMPLETADO
    val badgeBg = if (completado) EmeraldMintBg else AmberSoftBg
    val badgeBorder = if (completado) EmeraldSoftBg else AmberBorder
    val badgeText = if (completado) EmeraldTextDark else AmberTextDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TealBorder, RoundedCornerShape(24.dp))
            .clickable { expandido = !expandido },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(TealBrand, TealCyan, TealLight)))
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pedido #${pedido.id.take(6).uppercase()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "Cliente: ${pedido.cliente.nombre}" +
                                (pedido.mascota?.let { " · Mascota: ${it.nombre}" } ?: ""),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldTextDark
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(TealBrand, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = pedido.total.clp(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        // Menú contextual DropdownMenu por tarjeta de pedido
                        Box {
                            IconButton(
                                onClick = { menuFilaExpandido = true },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opciones del pedido",
                                    tint = StoneDark
                                )
                            }
                            DropdownMenu(
                                expanded = menuFilaExpandido,
                                onDismissRequest = { menuFilaExpandido = false },
                                modifier = Modifier.background(SurfaceWhite)
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (expandido) "Ocultar detalle" else "Ver detalle") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Detalle",
                                            tint = TealBrand
                                        )
                                    },
                                    onClick = {
                                        menuFilaExpandido = false
                                        expandido = !expandido
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (completado) "Pedido completado" else "Avanzar a ${pedido.estado.siguiente().etiqueta}"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Avanzar etapa",
                                            tint = if (completado) StoneMuted else EmeraldBrand
                                        )
                                    },
                                    enabled = !completado && !cargando,
                                    onClick = {
                                        menuFilaExpandido = false
                                        onAvanzarEstado()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Nuevo pedido para ${pedido.cliente.nombre.substringBefore(" ")}") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Nuevo pedido",
                                            tint = EmeraldTextDark
                                        )
                                    },
                                    onClick = {
                                        menuFilaExpandido = false
                                        onNuevoPedido()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Progreso determinado animado (etapas del pedido)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(badgeBg, RoundedCornerShape(50))
                            .border(1.dp, badgeBorder, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${pedido.estado.etiqueta} (${pedido.estado.etapa}/${EstadoPedido.TOTAL_ETAPAS})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeText
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (expandido) "Ocultar detalle" else "Ver detalle",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealTextDark
                        )
                        Icon(
                            imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Alternar detalle",
                            tint = TealTextDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { avanceAnimado },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (completado) EmeraldBrand else TealBrand,
                    trackColor = SurfaceTabTrack
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1. Registrado", fontSize = 9.sp, color = StoneMuted)
                    Text("2. Preparación", fontSize = 9.sp, color = StoneMuted)
                    Text("3. Completado", fontSize = 9.sp, color = StoneMuted)
                }

                // Detalle expandible con AnimatedVisibility (Fade In/Out + Expand/Shrink)
                AnimatedVisibility(
                    visible = expandido,
                    enter = fadeIn(animationSpec = tween(300)) + expandVertically(),
                    exit = fadeOut(animationSpec = tween(250)) + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(SurfaceWarmLow, RoundedCornerShape(14.dp))
                            .border(1.dp, BorderWarm, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DETALLE DE SERVICIOS Y PRODUCTOS (${pedido.productos.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TealTextDark
                        )
                        pedido.productos.forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• ${prod.nombre}",
                                    fontSize = 12.sp,
                                    color = StoneDark,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = prod.precio.clp(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StoneDark
                                )
                            }
                        }

                        HorizontalDivider(color = BorderWarm, modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", fontSize = 11.sp, color = StoneMuted)
                            Text(pedido.subtotal.clp(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StoneDark)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("IVA (19%)", fontSize = 11.sp, color = StoneMuted)
                            Text(pedido.iva.clp(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StoneDark)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total a pagar", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = StoneDark)
                            Text(pedido.total.clp(), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldTextDark)
                        }

                        if (!completado) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onAvanzarEstado,
                                enabled = !cargando,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
                            ) {
                                Text(
                                    text = "Avanzar a ${pedido.estado.siguiente().etiqueta} →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(TealSoftBg, RoundedCornerShape(10.dp))
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓ Atención completada satisfactoriamente",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealTextDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
