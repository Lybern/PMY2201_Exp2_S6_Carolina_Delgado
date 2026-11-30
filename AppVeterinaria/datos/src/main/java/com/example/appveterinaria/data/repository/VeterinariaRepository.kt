package com.example.appveterinaria.data.repository

import com.example.appveterinaria.data.model.CategoriaProducto
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.Consulta
import com.example.appveterinaria.data.model.EstadoPedido
import com.example.appveterinaria.data.model.Mascota
import com.example.appveterinaria.data.model.Pedido
import com.example.appveterinaria.data.model.Producto
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class DatosInicialesVeterinaria(
    val clientes: List<Cliente>,
    val mascotas: List<Mascota>,
    val catalogo: List<Producto>,
    val consultas: List<Consulta>,
    val pedidos: List<Pedido>
)

data class ResumenVeterinaria(
    val totalClientes: Int,
    val totalMascotas: Int,
    val totalPedidos: Int,
    val totalConsultas: Int,
    val ultimoCliente: String,
    val montoTotalPedidos: Double
)

/**
 * Repositorio centralizado del módulo :datos.
 * Administra en memoria clientes, mascotas, consultas, catálogo y pedidos,
 * evitando duplicación de dueños y almacenamiento de contraseñas en texto plano.
 */
class VeterinariaRepository {

    private val catalogoServicios = listOf(
        Producto(1, "Consulta Clínica General", CategoriaProducto.CONSULTA, 25000.0),
        Producto(2, "Vacuna Séxtuple / Triple Felina", CategoriaProducto.VACUNA, 18500.0),
        Producto(3, "Pack Control Sano & Desparasitación", CategoriaProducto.CONSULTA, 34990.0),
        Producto(4, "Ecografía Abdominal", CategoriaProducto.EXAMEN, 42000.0),
        Producto(5, "Alimento Terapéutico 3kg", CategoriaProducto.FARMACIA, 29900.0),
        Producto(6, "Profilaxis Dental Ultrasónica", CategoriaProducto.CONSULTA, 48000.0)
    )

    private val clientesMemoria = mutableListOf<Cliente>()
    private val mascotasMemoria = mutableListOf<Mascota>()
    private val consultasMemoria = mutableListOf<Consulta>()
    private val pedidosMemoria = mutableListOf<Pedido>()

    init {
        inicializarDatosBase()
    }

    private fun inicializarDatosBase() {
        clientesMemoria.clear()
        mascotasMemoria.clear()
        consultasMemoria.clear()
        pedidosMemoria.clear()

        val cliente1 = Cliente(
            nombre = "Carolina Delgado",
            telefono = "+56 9 8765 4321",
            correo = "carolina@vetcare.cl",
            direccion = "Av. Providencia 1420, Santiago",
            contraseniaHash = Seguridad.hashContrasenia("vet2026")
        )
        val cliente2 = Cliente(
            nombre = "Matías Rojas",
            telefono = "+56 9 9123 4567",
            correo = "matias.rojas@vetcare.cl",
            direccion = "Av. Apoquindo 845, Las Condes",
            contraseniaHash = Seguridad.hashContrasenia("vet2026")
        )
        clientesMemoria.addAll(listOf(cliente1, cliente2))

        val mascota1 = Mascota(
            nombre = "Luna",
            especie = "Perro",
            raza = "Golden Retriever",
            edad = 3,
            dueno = cliente1
        )
        val mascota2 = Mascota(
            nombre = "Milo",
            especie = "Gato",
            raza = "Siamés",
            edad = 2,
            dueno = cliente2
        )
        mascotasMemoria.addAll(listOf(mascota1, mascota2))

        consultasMemoria.addAll(
            listOf(
                Consulta(
                    mascota = mascota1,
                    motivo = "Control sano anual y refuerzo de vacuna",
                    veterinario = "Dra. Camila Herrera",
                    costo = 34990.0,
                    estado = "En atención"
                ),
                Consulta(
                    mascota = mascota2,
                    motivo = "Chequeo general y control de peso",
                    veterinario = "Dra. Sofía Valdés",
                    costo = 25000.0,
                    estado = "Completado"
                )
            )
        )

        pedidosMemoria.addAll(
            listOf(
                Pedido(
                    cliente = cliente1,
                    mascota = mascota1,
                    productos = listOf(catalogoServicios[2], catalogoServicios[1]),
                    estado = EstadoPedido.EN_PREPARACION
                ),
                Pedido(
                    cliente = cliente2,
                    mascota = mascota2,
                    productos = listOf(catalogoServicios[0], catalogoServicios[4]),
                    estado = EstadoPedido.COMPLETADO
                )
            )
        )
    }

    fun obtenerSnapshot(): DatosInicialesVeterinaria = DatosInicialesVeterinaria(
        clientes = clientesMemoria.toList(),
        mascotas = mascotasMemoria.toList(),
        catalogo = catalogoServicios.toList(),
        consultas = consultasMemoria.toList(),
        pedidos = pedidosMemoria.toList()
    )

    suspend fun cargarDatosIniciales(delayMs: Long = 2000L): DatosInicialesVeterinaria =
        withContext(Dispatchers.IO) {
            if (delayMs > 0) delay(delayMs)
            obtenerSnapshot()
        }

    suspend fun generarResumenAsync(delayMs: Long = 2500L): ResumenVeterinaria =
        withContext(Dispatchers.IO) {
            if (delayMs > 0) delay(delayMs)
            ResumenVeterinaria(
                totalClientes = clientesMemoria.size,
                totalMascotas = mascotasMemoria.size,
                totalPedidos = pedidosMemoria.size,
                totalConsultas = consultasMemoria.size,
                ultimoCliente = clientesMemoria.lastOrNull()?.nombre ?: "Sin registros",
                montoTotalPedidos = pedidosMemoria.sumOf { it.total }
            )
        }

    suspend fun registrarClienteYMascotaAsync(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long = 1500L
    ): Pair<Cliente, Mascota> = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val correoLimpio = correo.trim()
        val existeCorreo = clientesMemoria.any { it.correo.equals(correoLimpio, ignoreCase = true) }
        if (existeCorreo) {
            throw IllegalArgumentException(
                "Ya existe un cliente registrado con el correo $correoLimpio. Usa 'Mascota a dueño existente'."
            )
        }

        val nuevoCliente = Cliente(
            nombre = nombreDueno.trim(),
            telefono = telefono.trim(),
            correo = correoLimpio,
            direccion = direccion.ifBlank { "Santiago" }.trim(),
            contraseniaHash = Seguridad.hashContrasenia(contraseniaPlana)
        )
        val nuevaMascota = Mascota(
            nombre = nombreMascota.trim(),
            especie = especie.trim(),
            raza = raza.ifBlank { "Mestizo" }.trim(),
            edad = edad,
            dueno = nuevoCliente
        )

        clientesMemoria.add(nuevoCliente)
        mascotasMemoria.add(nuevaMascota)
        Pair(nuevoCliente, nuevaMascota)
    }

    suspend fun agregarMascotaAClienteAsync(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long = 1500L
    ): Mascota = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val dueno = clientesMemoria.find { it.id == clienteId }
            ?: throw IllegalArgumentException("El cliente seleccionado no existe.")

        val nuevaMascota = Mascota(
            nombre = nombreMascota.trim(),
            especie = especie.trim(),
            raza = raza.ifBlank { "Mestizo" }.trim(),
            edad = edad,
            dueno = dueno
        )
        mascotasMemoria.add(nuevaMascota)
        nuevaMascota
    }

    suspend fun registrarPedidoAsync(
        clienteId: String,
        mascotaId: String?,
        productos: List<Producto>,
        delayMs: Long = 1600L
    ): Pair<Pedido, Consulta?> = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        if (productos.isEmpty()) {
            throw IllegalArgumentException("Agrega al menos un servicio o producto antes de confirmar.")
        }

        val cliente = clientesMemoria.find { it.id == clienteId }
            ?: throw IllegalArgumentException("Selecciona un cliente válido para el pedido.")

        val mascota = mascotaId?.let { id ->
            mascotasMemoria.find { it.id == id && it.dueno.id == cliente.id }
        } ?: mascotasMemoria.firstOrNull { it.dueno.id == cliente.id }

        val nuevoPedido = Pedido(
            cliente = cliente,
            mascota = mascota,
            productos = productos.toList(),
            estado = EstadoPedido.REGISTRADO
        )
        val nuevaConsulta = mascota?.let {
            Consulta(
                mascota = it,
                motivo = productos.joinToString(", ") { prod -> prod.nombre },
                veterinario = "Dra. Camila Herrera",
                costo = nuevoPedido.total,
                estado = "En atención"
            )
        }

        pedidosMemoria.add(nuevoPedido)
        if (nuevaConsulta != null) {
            consultasMemoria.add(nuevaConsulta)
        }
        Pair(nuevoPedido, nuevaConsulta)
    }

    suspend fun avanzarEstadoPedidoAsync(
        pedidoId: String,
        delayMs: Long = 1200L
    ): Pedido = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val indice = pedidosMemoria.indexOfFirst { it.id == pedidoId }
        if (indice == -1) {
            throw IllegalArgumentException("No se encontró el pedido seleccionado.")
        }

        val actual = pedidosMemoria[indice]
        val actualizado = actual.copy(estado = actual.estado.siguiente())
        pedidosMemoria[indice] = actualizado
        actualizado
    }
}
