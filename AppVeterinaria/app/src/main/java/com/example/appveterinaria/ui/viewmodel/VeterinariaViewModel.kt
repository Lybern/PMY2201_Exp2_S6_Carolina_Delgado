package com.example.appveterinaria.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.Consulta
import com.example.appveterinaria.data.model.Mascota
import com.example.appveterinaria.data.model.Pedido
import com.example.appveterinaria.data.model.Producto
import com.example.appveterinaria.data.repository.VeterinariaRepository
import com.example.appveterinaria.util.Validaciones
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.launch

class VeterinariaViewModel(
    private val repository: VeterinariaRepository = VeterinariaRepository()
) : ViewModel() {

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeCarga = MutableLiveData("")
    val mensajeCarga: LiveData<String> = _mensajeCarga

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _mascotas = MutableLiveData<List<Mascota>>(emptyList())
    val mascotas: LiveData<List<Mascota>> = _mascotas

    private val _consultas = MutableLiveData<List<Consulta>>(emptyList())
    val consultas: LiveData<List<Consulta>> = _consultas

    private val _catalogo = MutableLiveData<List<Producto>>(emptyList())
    val catalogo: LiveData<List<Producto>> = _catalogo

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _carrito = MutableLiveData<Map<Producto, Int>>(emptyMap())
    val carrito: LiveData<Map<Producto, Int>> = _carrito

    private val _clienteSeleccionadoId = MutableLiveData<String?>(null)
    val clienteSeleccionadoId: LiveData<String?> = _clienteSeleccionadoId

    private val _mascotaSeleccionadaId = MutableLiveData<String?>(null)
    val mascotaSeleccionadaId: LiveData<String?> = _mascotaSeleccionadaId

    private val _mensajeEstado = MutableLiveData("")
    val mensajeEstado: LiveData<String> = _mensajeEstado

    private val _esErrorMensaje = MutableLiveData(false)
    val esErrorMensaje: LiveData<Boolean> = _esErrorMensaje

    val totalClientes: LiveData<Int> = clientes.map { it.size }
    val totalMascotas: LiveData<Int> = mascotas.map { it.size }
    val totalPedidos: LiveData<Int> = pedidos.map { it.size }
    val ultimoCliente: LiveData<String> = clientes.map { lista ->
        lista.lastOrNull()?.nombre ?: "Sin registros"
    }

    val totalCarrito: LiveData<Double> = carrito.map { mapa ->
        val subtotal = mapa.entries.sumOf { (producto, cantidad) -> producto.precio * cantidad }
        subtotal * 1.19
    }

    val cantidadCarrito: LiveData<Int> = carrito.map { mapa ->
        mapa.values.sum()
    }

    init {
        cargarDatos()
    }

    private fun sincronizarDesdeRepositorio() {
        val datos = repository.obtenerSnapshot()
        _clientes.value = datos.clientes
        _mascotas.value = datos.mascotas
        _catalogo.value = datos.catalogo
        _consultas.value = datos.consultas
        _pedidos.value = datos.pedidos

        // Asegura que siempre exista un cliente y mascota válidos seleccionados para pedidos
        val clienteActualValido = datos.clientes.any { it.id == _clienteSeleccionadoId.value }
        if (!clienteActualValido) {
            val primero = datos.clientes.firstOrNull()
            _clienteSeleccionadoId.value = primero?.id
            _mascotaSeleccionadaId.value = primero?.let { c ->
                datos.mascotas.firstOrNull { it.dueno.id == c.id }?.id
            }
        } else {
            val clienteId = _clienteSeleccionadoId.value
            val mascotasCliente = datos.mascotas.filter { it.dueno.id == clienteId }
            val mascotaActualValida = mascotasCliente.any { it.id == _mascotaSeleccionadaId.value }
            if (!mascotaActualValida) {
                _mascotaSeleccionadaId.value = mascotasCliente.firstOrNull()?.id
            }
        }
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Cargando datos desde el módulo de datos..."
            try {
                repository.cargarDatosIniciales()
                sincronizarDesdeRepositorio()
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = "Error al cargar datos: ${e.message ?: "Intenta nuevamente."}"
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }

    fun generarResumen() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Generando resumen de clientes y pedidos..."
            _mensajeEstado.value = ""
            try {
                val resumen = repository.generarResumenAsync()
                sincronizarDesdeRepositorio()
                _esErrorMensaje.value = false
                _mensajeEstado.value =
                    "Resumen actualizado: ${resumen.totalClientes} clientes, ${resumen.totalMascotas} mascotas y ${resumen.totalPedidos} pedidos (Total acumulado: ${resumen.montoTotalPedidos.clp()})."
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = "No se pudo generar el resumen: ${e.message ?: "Error inesperado."}"
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }

    fun limpiarMensaje() {
        _mensajeEstado.value = ""
        _esErrorMensaje.value = false
    }

    fun seleccionarClienteParaPedido(clienteId: String) {
        _clienteSeleccionadoId.value = clienteId
        val primeraMascota = _mascotas.value.orEmpty().firstOrNull { it.dueno.id == clienteId }
        _mascotaSeleccionadaId.value = primeraMascota?.id
    }

    fun seleccionarMascotaParaPedido(mascotaId: String) {
        _mascotaSeleccionadaId.value = mascotaId
    }

    fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contrasenia: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edadTexto: String,
        onExito: () -> Unit = {}
    ) {
        val error = Validaciones.validarRegistro(
            nombreDueno = nombreDueno,
            correo = correo,
            telefono = telefono,
            contrasenia = contrasenia,
            nombreMascota = nombreMascota,
            edadTexto = edadTexto
        )
        if (error != null) {
            _esErrorMensaje.value = true
            _mensajeEstado.value = error
            return
        }

        val edad = edadTexto.filter { it.isDigit() }.toInt()

        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Registrando cliente y mascota..."
            try {
                val (nuevoCliente, nuevaMascota) = repository.registrarClienteYMascotaAsync(
                    nombreDueno = nombreDueno,
                    correo = correo,
                    telefono = telefono,
                    direccion = direccion,
                    contraseniaPlana = contrasenia,
                    nombreMascota = nombreMascota,
                    especie = especie,
                    raza = raza,
                    edad = edad
                )
                sincronizarDesdeRepositorio()
                _clienteSeleccionadoId.value = nuevoCliente.id
                _mascotaSeleccionadaId.value = nuevaMascota.id
                _esErrorMensaje.value = false
                _mensajeEstado.value =
                    "Registrado: ${nuevoCliente.nombre} con ${nuevaMascota.nombre} (${nuevaMascota.especie}). Total clientes: ${_clientes.value?.size}"
                onExito()
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = e.message ?: "Error al registrar cliente y mascota."
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }

    fun agregarMascotaADuenoExistente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edadTexto: String,
        onExito: () -> Unit = {}
    ) {
        if (clienteId.isBlank()) {
            _esErrorMensaje.value = true
            _mensajeEstado.value = "Selecciona un dueño registrado."
            return
        }
        val error = Validaciones.validarMascota(
            nombreMascota = nombreMascota,
            edadTexto = edadTexto
        )
        if (error != null) {
            _esErrorMensaje.value = true
            _mensajeEstado.value = error
            return
        }

        val edad = edadTexto.filter { it.isDigit() }.toInt()

        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Asociando nueva mascota al dueño..."
            try {
                val nuevaMascota = repository.agregarMascotaAClienteAsync(
                    clienteId = clienteId,
                    nombreMascota = nombreMascota,
                    especie = especie,
                    raza = raza,
                    edad = edad
                )
                sincronizarDesdeRepositorio()
                _clienteSeleccionadoId.value = nuevaMascota.dueno.id
                _mascotaSeleccionadaId.value = nuevaMascota.id
                val cantidadMascotasDueno = _mascotas.value.orEmpty().count { it.dueno.id == clienteId }
                _esErrorMensaje.value = false
                _mensajeEstado.value =
                    "Mascota ${nuevaMascota.nombre} asociada a ${nuevaMascota.dueno.nombre} ($cantidadMascotasDueno mascotas registradas, sin duplicar dueño)."
                onExito()
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = e.message ?: "Error al asociar mascota."
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }

    fun agregarProducto(producto: Producto) {
        val actual = _carrito.value.orEmpty()
        _carrito.value = actual + (producto to (actual[producto] ?: 0) + 1)
    }

    fun quitarProducto(producto: Producto) {
        val actual = _carrito.value.orEmpty().toMutableMap()
        val cantidad = actual[producto] ?: return
        if (cantidad <= 1) {
            actual.remove(producto)
        } else {
            actual[producto] = cantidad - 1
        }
        _carrito.value = actual
    }

    fun vaciarCarrito() {
        _carrito.value = emptyMap()
    }

    fun confirmarPedido() {
        val productosSeleccionados = _carrito.value.orEmpty()
            .flatMap { (producto, cantidad) -> List(cantidad) { producto } }

        if (productosSeleccionados.isEmpty()) {
            _esErrorMensaje.value = true
            _mensajeEstado.value = "Agrega al menos un servicio o producto antes de confirmar."
            return
        }

        val clienteId = _clienteSeleccionadoId.value
        if (clienteId.isNullOrBlank()) {
            _esErrorMensaje.value = true
            _mensajeEstado.value = "Selecciona un cliente antes de confirmar el pedido."
            return
        }

        val mascotaId = _mascotaSeleccionadaId.value

        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Confirmando pedido y generando consulta..."
            try {
                val (nuevoPedido, _) = repository.registrarPedidoAsync(
                    clienteId = clienteId,
                    mascotaId = mascotaId,
                    productos = productosSeleccionados
                )
                sincronizarDesdeRepositorio()
                _carrito.value = emptyMap()
                _esErrorMensaje.value = false
                val detalleMascota = nuevoPedido.mascota?.let { " (Mascota: ${it.nombre})" } ?: ""
                _mensajeEstado.value =
                    "Pedido #${nuevoPedido.id.take(5).uppercase()} confirmado para ${nuevoPedido.cliente.nombre}$detalleMascota. Total: ${nuevoPedido.total.clp()}"
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = e.message ?: "Error al confirmar el pedido."
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }

    fun avanzarEstadoPedido(pedidoId: String) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Actualizando progreso del pedido..."
            try {
                val actualizado = repository.avanzarEstadoPedidoAsync(pedidoId)
                sincronizarDesdeRepositorio()
                _esErrorMensaje.value = false
                _mensajeEstado.value =
                    "Pedido #${actualizado.id.take(5).uppercase()} actualizado a: ${actualizado.estado.etiqueta} (${actualizado.estado.etapa}/3)."
            } catch (e: Exception) {
                _esErrorMensaje.value = true
                _mensajeEstado.value = e.message ?: "No se pudo actualizar el pedido."
            } finally {
                _cargando.value = false
                _mensajeCarga.value = ""
            }
        }
    }
}
