package com.example.appveterinaria.data.model

import java.util.UUID

enum class EstadoPedido(val etiqueta: String, val etapa: Int) {
    REGISTRADO("Registrado", 1),
    EN_PREPARACION("En preparación", 2),
    COMPLETADO("Completado", 3);

    fun siguiente(): EstadoPedido = when (this) {
        REGISTRADO -> EN_PREPARACION
        EN_PREPARACION -> COMPLETADO
        COMPLETADO -> COMPLETADO
    }

    companion object {
        const val TOTAL_ETAPAS = 3
    }
}

data class Pedido(
    val id: String = UUID.randomUUID().toString(),
    val cliente: Cliente,
    val mascota: Mascota? = null,
    val productos: List<Producto>,
    val estado: EstadoPedido = EstadoPedido.REGISTRADO
) {
    val subtotal: Double
        get() = productos.sumOf { it.precio }

    val iva: Double
        get() = subtotal * 0.19

    val total: Double
        get() = subtotal + iva

    val progreso: Float
        get() = estado.etapa / EstadoPedido.TOTAL_ETAPAS.toFloat()
}
