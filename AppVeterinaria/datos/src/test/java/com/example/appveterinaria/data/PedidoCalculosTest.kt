package com.example.appveterinaria.data

import com.example.appveterinaria.data.model.CategoriaProducto
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.EstadoPedido
import com.example.appveterinaria.data.model.Pedido
import com.example.appveterinaria.data.model.Producto
import org.junit.Assert.assertEquals
import org.junit.Test

class PedidoCalculosTest {

    private val clienteDemo = Cliente(
        nombre = "Ana Rojas",
        telefono = "+56 9 1111 2222",
        correo = "ana@vetcare.cl",
        direccion = "Santiago"
    )

    @Test
    fun calculoPedido_subtotalIvaYTotalSonExactos() {
        val productos = listOf(
            Producto(1, "Consulta", CategoriaProducto.CONSULTA, 25000.0),
            Producto(2, "Vacuna", CategoriaProducto.VACUNA, 15000.0)
        )
        val pedido = Pedido(cliente = clienteDemo, productos = productos)

        assertEquals(40000.0, pedido.subtotal, 0.01)
        assertEquals(7600.0, pedido.iva, 0.01)
        assertEquals(47600.0, pedido.total, 0.01)
    }

    @Test
    fun estadoPedido_progresoYAvanceDeEtapas() {
        val pedido = Pedido(
            cliente = clienteDemo,
            productos = emptyList(),
            estado = EstadoPedido.REGISTRADO
        )

        assertEquals(1f / 3f, pedido.progreso, 0.001f)
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.EN_PREPARACION.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.COMPLETADO.siguiente())
    }
}
