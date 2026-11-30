package com.example.appveterinaria.data

import com.example.appveterinaria.data.model.EstadoPedido
import com.example.appveterinaria.data.repository.VeterinariaRepository
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class VeterinariaRepositoryTest {

    @Test
    fun registrarClienteYMascota_guardaHashYNoTextoPlano() = runBlocking {
        val repo = VeterinariaRepository()
        val iniciales = repo.obtenerSnapshot().clientes.size

        val (cliente, mascota) = repo.registrarClienteYMascotaAsync(
            nombreDueno = "Fernanda Lagos",
            correo = "fernanda@vetcare.cl",
            telefono = "+56 9 5555 4444",
            direccion = "Ñuñoa",
            contraseniaPlana = "claveSegura",
            nombreMascota = "Toby",
            especie = "Perro",
            raza = "Beagle",
            edad = 4,
            delayMs = 0L
        )

        val snapshot = repo.obtenerSnapshot()
        assertEquals(iniciales + 1, snapshot.clientes.size)
        assertEquals("Toby", mascota.nombre)
        assertNotEquals("claveSegura", cliente.contraseniaHash)
        assertTrue(Seguridad.verificarContrasenia("claveSegura", cliente.contraseniaHash))
    }

    @Test
    fun agregarMascotaAClienteExistente_noDuplicaDueno() = runBlocking {
        val repo = VeterinariaRepository()
        val snapshotInicial = repo.obtenerSnapshot()
        val clienteExistente = snapshotInicial.clientes.first()
        val cantidadClientesInicial = snapshotInicial.clientes.size
        val cantidadMascotasInicial = snapshotInicial.mascotas.size

        val nuevaMascota = repo.agregarMascotaAClienteAsync(
            clienteId = clienteExistente.id,
            nombreMascota = "Nala",
            especie = "Gato",
            raza = "Persa",
            edad = 1,
            delayMs = 0L
        )

        val snapshotFinal = repo.obtenerSnapshot()
        assertEquals(cantidadClientesInicial, snapshotFinal.clientes.size)
        assertEquals(cantidadMascotasInicial + 1, snapshotFinal.mascotas.size)
        assertEquals(clienteExistente.id, nuevaMascota.dueno.id)
    }

    @Test
    fun registrarClienteDuplicado_lanzaExcepcion() = runBlocking {
        val repo = VeterinariaRepository()
        try {
            repo.registrarClienteYMascotaAsync(
                nombreDueno = "Duplicado",
                correo = "carolina@vetcare.cl",
                telefono = "+56 9 8765 4321",
                direccion = "Santiago",
                contraseniaPlana = "1234",
                nombreMascota = "Max",
                especie = "Perro",
                raza = "Poodle",
                edad = 2,
                delayMs = 0L
            )
            fail("Debió lanzar IllegalArgumentException por correo duplicado")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Ya existe un cliente"))
        }
    }

    @Test
    fun registrarPedidoYAvanzarEstado_asignaClienteYMascotaSeleccionados() = runBlocking {
        val repo = VeterinariaRepository()
        val snapshot = repo.obtenerSnapshot()
        val primerCliente = snapshot.clientes.first()
        val mascotaPrimerCliente = snapshot.mascotas.first { it.dueno.id == primerCliente.id }
        val servicio = snapshot.catalogo.first()

        val (pedido, _) = repo.registrarPedidoAsync(
            clienteId = primerCliente.id,
            mascotaId = mascotaPrimerCliente.id,
            productos = listOf(servicio),
            delayMs = 0L
        )

        assertEquals(primerCliente.id, pedido.cliente.id)
        assertEquals(mascotaPrimerCliente.id, pedido.mascota?.id)
        assertEquals(EstadoPedido.REGISTRADO, pedido.estado)

        val pedidoAvanzado = repo.avanzarEstadoPedidoAsync(pedido.id, delayMs = 0L)
        assertEquals(EstadoPedido.EN_PREPARACION, pedidoAvanzado.estado)
    }
}
