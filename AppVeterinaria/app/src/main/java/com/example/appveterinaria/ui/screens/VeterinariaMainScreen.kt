package com.example.appveterinaria.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appveterinaria.ui.components.BarraSuperiorConMenu
import com.example.appveterinaria.ui.components.IndicadorProgresoCard
import com.example.appveterinaria.ui.navigation.Rutas
import com.example.appveterinaria.ui.theme.CanvasCream
import com.example.appveterinaria.ui.theme.EmeraldBrand
import com.example.appveterinaria.ui.theme.EmeraldMintBg
import com.example.appveterinaria.ui.theme.EmeraldTextDark
import com.example.appveterinaria.ui.theme.ErrorRed
import com.example.appveterinaria.ui.theme.StoneDark
import com.example.appveterinaria.ui.theme.StoneMuted
import com.example.appveterinaria.ui.theme.SurfaceWhite
import com.example.appveterinaria.ui.viewmodel.VeterinariaViewModel

private data class DestinoNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

@Composable
fun VeterinariaMainScreen(
    modifier: Modifier = Modifier,
    vm: VeterinariaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route ?: Rutas.INICIO

    val cargando by vm.cargando.observeAsState(false)
    val mensajeCarga by vm.mensajeCarga.observeAsState("")
    val clientes by vm.clientes.observeAsState(emptyList())
    val mascotas by vm.mascotas.observeAsState(emptyList())
    val consultas by vm.consultas.observeAsState(emptyList())
    val catalogo by vm.catalogo.observeAsState(emptyList())
    val pedidos by vm.pedidos.observeAsState(emptyList())
    val carrito by vm.carrito.observeAsState(emptyMap())
    val clienteSeleccionadoId by vm.clienteSeleccionadoId.observeAsState(null)
    val mascotaSeleccionadaId by vm.mascotaSeleccionadaId.observeAsState(null)
    val mensajeEstado by vm.mensajeEstado.observeAsState("")
    val esErrorMensaje by vm.esErrorMensaje.observeAsState(false)

    val totalClientes by vm.totalClientes.observeAsState(0)
    val totalMascotas by vm.totalMascotas.observeAsState(0)
    val totalPedidos by vm.totalPedidos.observeAsState(0)
    val ultimoCliente by vm.ultimoCliente.observeAsState("Sin registros")
    val totalCarrito by vm.totalCarrito.observeAsState(0.0)
    val cantidadCarrito by vm.cantidadCarrito.observeAsState(0)

    val destinos = remember {
        listOf(
            DestinoNavegacion(Rutas.INICIO, "Inicio", Icons.Default.Home),
            DestinoNavegacion(Rutas.CLIENTES, "Clientes", Icons.Default.Person),
            DestinoNavegacion(Rutas.PRODUCTOS, "Productos", Icons.Default.ShoppingCart),
            DestinoNavegacion(Rutas.PEDIDOS, "Pedidos", Icons.AutoMirrored.Filled.List)
        )
    }

    fun navegarA(ruta: String) {
        if (rutaActual == ruta) return
        vm.limpiarMensaje()
        navController.navigate(ruta) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Muestra un Snackbar flotante cada vez que cambia mensajeEstado (apuntes de clase S6)
    LaunchedEffect(mensajeEstado) {
        if (mensajeEstado.isNotBlank()) {
            snackbarHostState.showSnackbar(
                message = mensajeEstado,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CanvasCream,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (esErrorMensaje) ErrorRed else StoneDark,
                    contentColor = SurfaceWhite,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        topBar = {
            BarraSuperiorConMenu(
                rutaActual = rutaActual,
                cargando = cargando,
                onNavegar = { destino -> navegarA(destino) },
                onGenerarResumen = { vm.generarResumen() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceWhite) {
                destinos.forEach { destino ->
                    val seleccionado = rutaActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick = { navegarA(destino.ruta) },
                        icon = {
                            Icon(
                                imageVector = destino.icono,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = {
                            Text(
                                text = destino.etiqueta,
                                fontSize = 11.sp,
                                fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldBrand,
                            selectedTextColor = EmeraldTextDark,
                            indicatorColor = EmeraldMintBg,
                            unselectedIconColor = StoneMuted,
                            unselectedTextColor = StoneMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Notificación global de progreso: siempre visible arriba en cualquier pantalla y posición de scroll
            IndicadorProgresoCard(
                cargando = cargando,
                mensajeCarga = mensajeCarga,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // NavHost con transiciones suaves Fade In / Fade Out entre pantallas
            NavHost(
                navController = navController,
                startDestination = Rutas.INICIO,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                enterTransition = { fadeIn(animationSpec = tween(durationMillis = 350)) },
                exitTransition = { fadeOut(animationSpec = tween(durationMillis = 300)) },
                popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 350)) },
                popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 300)) }
            ) {
            composable(Rutas.INICIO) {
                InicioScreen(
                    totalClientes = totalClientes,
                    totalMascotas = totalMascotas,
                    totalPedidos = totalPedidos,
                    ultimoCliente = ultimoCliente,
                    clientes = clientes,
                    mascotas = mascotas,
                    consultas = consultas,
                    cargando = cargando,
                    mensajeCarga = mensajeCarga,
                    mensajeEstado = mensajeEstado,
                    esErrorMensaje = esErrorMensaje,
                    onLimpiarMensaje = { vm.limpiarMensaje() },
                    onIrAClientes = { navegarA(Rutas.CLIENTES) },
                    onIrAProductos = { navegarA(Rutas.PRODUCTOS) },
                    onIrAPedidos = { navegarA(Rutas.PEDIDOS) },
                    onGenerarResumen = { vm.generarResumen() }
                )
            }

            composable(Rutas.CLIENTES) {
                RegistroScreen(
                    totalClientes = totalClientes,
                    totalMascotas = totalMascotas,
                    totalPedidos = totalPedidos,
                    ultimoCliente = ultimoCliente,
                    clientes = clientes,
                    mascotas = mascotas,
                    cargando = cargando,
                    mensajeCarga = mensajeCarga,
                    mensajeEstado = mensajeEstado,
                    esErrorMensaje = esErrorMensaje,
                    onRegistrarNuevo = { nombreDueno, correo, telefono, direccion, contrasenia, nombreMascota, especie, raza, edad, onExito ->
                        vm.registrarClienteYMascota(
                            nombreDueno = nombreDueno,
                            correo = correo,
                            telefono = telefono,
                            direccion = direccion,
                            contrasenia = contrasenia,
                            nombreMascota = nombreMascota,
                            especie = especie,
                            raza = raza,
                            edadTexto = edad,
                            onExito = onExito
                        )
                    },
                    onAgregarMascotaExistente = { clienteId, nombreMascota, especie, raza, edad, onExito ->
                        vm.agregarMascotaADuenoExistente(
                            clienteId = clienteId,
                            nombreMascota = nombreMascota,
                            especie = especie,
                            raza = raza,
                            edadTexto = edad,
                            onExito = onExito
                        )
                    },
                    onLimpiarMensaje = { vm.limpiarMensaje() },
                    onIrAProductos = { navegarA(Rutas.PRODUCTOS) }
                )
            }

            composable(Rutas.PRODUCTOS) {
                CatalogoScreen(
                    totalClientes = totalClientes,
                    totalMascotas = totalMascotas,
                    totalPedidos = totalPedidos,
                    ultimoCliente = ultimoCliente,
                    clientes = clientes,
                    mascotas = mascotas,
                    clienteSeleccionadoId = clienteSeleccionadoId,
                    mascotaSeleccionadaId = mascotaSeleccionadaId,
                    catalogo = catalogo,
                    carrito = carrito,
                    totalCarrito = totalCarrito,
                    cantidadCarrito = cantidadCarrito,
                    cargando = cargando,
                    mensajeCarga = mensajeCarga,
                    mensajeEstado = mensajeEstado,
                    esErrorMensaje = esErrorMensaje,
                    onSeleccionarCliente = { vm.seleccionarClienteParaPedido(it) },
                    onSeleccionarMascota = { vm.seleccionarMascotaParaPedido(it) },
                    onAgregar = { vm.agregarProducto(it) },
                    onQuitar = { vm.quitarProducto(it) },
                    onVaciar = { vm.vaciarCarrito() },
                    onConfirmar = { vm.confirmarPedido() },
                    onLimpiarMensaje = { vm.limpiarMensaje() },
                    onIrAPedidos = { navegarA(Rutas.PEDIDOS) }
                )
            }

            composable(Rutas.PEDIDOS) {
                PedidosScreen(
                    pedidos = pedidos,
                    cargando = cargando,
                    mensajeCarga = mensajeCarga,
                    mensajeEstado = mensajeEstado,
                    esErrorMensaje = esErrorMensaje,
                    onAvanzarEstado = { vm.avanzarEstadoPedido(it) },
                    onNuevoPedidoParaCliente = { clienteId ->
                        vm.seleccionarClienteParaPedido(clienteId)
                        navegarA(Rutas.PRODUCTOS)
                    },
                    onLimpiarMensaje = { vm.limpiarMensaje() }
                )
            }
        }
        }
    }
}
