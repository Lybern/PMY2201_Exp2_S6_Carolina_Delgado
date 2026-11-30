package com.example.appveterinaria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.Consulta
import com.example.appveterinaria.data.model.Mascota
import com.example.appveterinaria.ui.components.AvisoEstadoAnimado
import com.example.appveterinaria.ui.components.IndicadorProgresoCard
import com.example.appveterinaria.ui.theme.AmberBorder
import com.example.appveterinaria.ui.theme.AmberBrand
import com.example.appveterinaria.ui.theme.AmberCreamBg
import com.example.appveterinaria.ui.theme.AmberDeep
import com.example.appveterinaria.ui.theme.AmberGold
import com.example.appveterinaria.ui.theme.AmberSoftBg
import com.example.appveterinaria.ui.theme.AmberTextDark
import com.example.appveterinaria.ui.theme.AppVeterinariaTheme
import com.example.appveterinaria.ui.theme.BorderWarm
import com.example.appveterinaria.ui.theme.CanvasCream
import com.example.appveterinaria.ui.theme.EmeraldBrand
import com.example.appveterinaria.ui.theme.EmeraldDark
import com.example.appveterinaria.ui.theme.EmeraldMintBg
import com.example.appveterinaria.ui.theme.EmeraldSoftBg
import com.example.appveterinaria.ui.theme.EmeraldTextDark
import com.example.appveterinaria.ui.theme.StoneDark
import com.example.appveterinaria.ui.theme.StoneMuted
import com.example.appveterinaria.ui.theme.SurfaceTabTrack
import com.example.appveterinaria.ui.theme.SurfaceWarmLow
import com.example.appveterinaria.ui.theme.SurfaceWhite
import com.example.appveterinaria.ui.theme.TealBadgeBg
import com.example.appveterinaria.ui.theme.TealBorder
import com.example.appveterinaria.ui.theme.TealBrand
import com.example.appveterinaria.ui.theme.TealCyan
import com.example.appveterinaria.ui.theme.TealLight
import com.example.appveterinaria.ui.theme.TealSoftBg
import com.example.appveterinaria.ui.theme.TealTextDark
import com.example.appveterinaria.util.clp

@Composable
fun InicioScreen(
    totalClientes: Int,
    totalMascotas: Int,
    totalPedidos: Int,
    ultimoCliente: String,
    clientes: List<Cliente>,
    mascotas: List<Mascota>,
    consultas: List<Consulta>,
    cargando: Boolean,
    mensajeCarga: String,
    mensajeEstado: String,
    esErrorMensaje: Boolean,
    onLimpiarMensaje: () -> Unit,
    onIrAClientes: () -> Unit,
    onIrAProductos: () -> Unit,
    onIrAPedidos: () -> Unit,
    onGenerarResumen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var seccionActiva by rememberSaveable { mutableStateOf("clientes") }

    // Animación Fade In suave al iniciar la pantalla principal con AnimatedVisibility
    var pantallaVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        pantallaVisible = true
    }

    AnimatedVisibility(
        visible = pantallaVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 600)) +
            slideInVertically(animationSpec = tween(durationMillis = 450)) { it / 16 },
        exit = fadeOut(animationSpec = tween(durationMillis = 300)),
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasCream),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panel Principal",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "Gestión de dueños, mascotas, consultas y pedidos",
                            fontSize = 12.sp,
                            color = StoneMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(listOf(AmberSoftBg, AmberBorder)),
                                RoundedCornerShape(50)
                            )
                            .border(1.dp, AmberGold, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "● ${consultas.size} citas",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberTextDark
                        )
                    }
                }
            }

            // Notificación dinámica de progreso con AnimatedVisibility
            item {
                IndicadorProgresoCard(
                    cargando = cargando,
                    mensajeCarga = mensajeCarga
                )
            }

            // Aviso animado de confirmación o error
            item {
                AvisoEstadoAnimado(
                    mensaje = mensajeEstado,
                    esError = esErrorMensaje,
                    onCerrar = onLimpiarMensaje
                )
            }

            // Tarjeta de resumen en tiempo real
            item {
                ResumenSistemaCard(
                    totalClientes = totalClientes,
                    totalMascotas = totalMascotas,
                    totalPedidos = totalPedidos,
                    ultimoCliente = ultimoCliente,
                    cargando = cargando,
                    onGenerarResumen = onGenerarResumen
                )
            }

            // Pestañas segmentadas para explorar el listado dinámico
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FiltroTab(
                        texto = "Clientes (${clientes.size})",
                        activo = seccionActiva == "clientes",
                        onClick = { seccionActiva = "clientes" },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Mascotas (${mascotas.size})",
                        activo = seccionActiva == "mascotas",
                        onClick = { seccionActiva = "mascotas" },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Consultas (${consultas.size})",
                        activo = seccionActiva == "consultas",
                        onClick = { seccionActiva = "consultas" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Transición Fade In/Out (Crossfade) al cambiar de pestaña
            item {
                Crossfade(
                    targetState = seccionActiva,
                    animationSpec = tween(durationMillis = 300),
                    label = "crossfadeSeccionInicio"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (tab) {
                            "clientes" -> {
                                clientes.forEach { cliente ->
                                    val mascotasDelDueno = mascotas.filter { it.dueno.id == cliente.id }
                                    ClienteResumenCard(
                                        cliente = cliente,
                                        mascotasDelDueno = mascotasDelDueno
                                    )
                                }
                            }
                            "mascotas" -> {
                                mascotas.forEach { mascota ->
                                    MascotaItemCard(mascota = mascota)
                                }
                            }
                            "consultas" -> {
                                consultas.forEach { consulta ->
                                    ConsultaItemCard(consulta = consulta)
                                }
                            }
                        }
                    }
                }
            }

            // Recomendaciones clínicas
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberBorder, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberSoftBg)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(SurfaceWhite, CircleShape)
                                .border(1.dp, AmberGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberDeep
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Recomendaciones para tu visita:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StoneDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Recuerda traer la cartilla de vacunación y llevar a tus mascotas con correa o en transportín seguro.",
                                fontSize = 11.sp,
                                color = AmberTextDark,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Accesos rápidos con degradados de marca
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand))
                                )
                                .clickable { onIrAClientes() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ Cliente / Mascota",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(AmberBrand, AmberDeep))
                                )
                                .clickable { onIrAProductos() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ Nuevo Pedido",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(TealSoftBg)
                            .border(1.dp, TealBorder, RoundedCornerShape(16.dp))
                            .clickable { onIrAPedidos() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ver seguimiento de pedidos ($totalPedidos) →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TealTextDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltroTab(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (activo) StoneDark else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            fontSize = 11.sp,
            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (activo) SurfaceWhite else StoneMuted
        )
    }
}

@Composable
private fun ClienteResumenCard(
    cliente: Cliente,
    mascotasDelDueno: List<Mascota>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldSoftBg, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand)))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cliente.nombre,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = cliente.correo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmeraldTextDark
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(EmeraldMintBg, RoundedCornerShape(50))
                            .border(1.dp, EmeraldSoftBg, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🐾 ${mascotasDelDueno.size} mascota${if (mascotasDelDueno.size == 1) "" else "s"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWarmLow, RoundedCornerShape(12.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val nombresMascotas = if (mascotasDelDueno.isEmpty()) {
                        "Sin mascotas asociadas"
                    } else {
                        mascotasDelDueno.joinToString(", ") { "${it.nombre} (${it.especie})" }
                    }
                    Column {
                        Text(
                            text = "📍 ${cliente.direccion}  •  📞 ${cliente.telefono}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StoneDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Mascotas: $nombresMascotas",
                            fontSize = 11.sp,
                            color = StoneMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MascotaItemCard(mascota: Mascota) {
    val esGato = mascota.especie.equals("Gato", ignoreCase = true)
    val accentColors = if (esGato) listOf(TealBrand, TealCyan, TealLight) else listOf(AmberBrand, AmberDeep, AmberGold)
    val avatarBg = if (esGato) TealBadgeBg else AmberSoftBg
    val badgeText = if (esGato) TealTextDark else AmberTextDark
    val borderColor = if (esGato) TealBorder else AmberBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(accentColors))
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(avatarBg, RoundedCornerShape(16.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = if (esGato) "🐱" else "🐕", fontSize = 24.sp)
                            Text(
                                text = mascota.especie.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = badgeText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mascota.nombre,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "${mascota.edad} años · ${mascota.raza}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StoneMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dueño: ${mascota.dueno.nombre}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWarmLow, RoundedCornerShape(12.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "📍 ${mascota.dueno.direccion}  •  📞 ${mascota.dueno.telefono}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StoneDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsultaItemCard(consulta: Consulta) {
    val esGato = consulta.mascota.especie.equals("Gato", ignoreCase = true)
    val accentColors = if (esGato) listOf(TealBrand, TealCyan, TealLight) else listOf(AmberBrand, AmberDeep, AmberGold)
    val boxBg = if (esGato) TealSoftBg else AmberCreamBg
    val borderColor = if (esGato) TealBorder else AmberBorder
    val pillBg = if (esGato) TealBrand else AmberBrand
    val titleColor = if (esGato) TealTextDark else AmberTextDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(accentColors))
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(boxBg, RoundedCornerShape(50))
                            .border(1.dp, borderColor, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "✓ ${consulta.estado}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(pillBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = consulta.costo.clp(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${consulta.mascota.nombre} · ${consulta.mascota.raza}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = consulta.motivo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldMintBg, RoundedCornerShape(12.dp))
                        .border(1.dp, EmeraldSoftBg, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = consulta.veterinario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "Dueño: ${consulta.mascota.dueno.nombre}",
                            fontSize = 11.sp,
                            color = StoneMuted
                        )
                    }
                    Text(
                        text = "✓ Asignada",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldTextDark
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InicioPreview() {
    val clienteDemo = Cliente(
        nombre = "Carolina Delgado",
        telefono = "+56 9 8765 4321",
        correo = "carolina@vetcare.cl",
        direccion = "Av. Providencia 1420"
    )
    val mascotaDemo = Mascota(
        nombre = "Luna",
        especie = "Perro",
        raza = "Golden Retriever",
        edad = 3,
        dueno = clienteDemo
    )
    AppVeterinariaTheme {
        InicioScreen(
            totalClientes = 2,
            totalMascotas = 2,
            totalPedidos = 2,
            ultimoCliente = "Matías Rojas",
            clientes = listOf(clienteDemo),
            mascotas = listOf(mascotaDemo),
            consultas = emptyList(),
            cargando = false,
            mensajeCarga = "",
            mensajeEstado = "",
            esErrorMensaje = false,
            onLimpiarMensaje = {},
            onIrAClientes = {},
            onIrAProductos = {},
            onIrAPedidos = {},
            onGenerarResumen = {}
        )
    }
}
