package com.gestion_de_pedidos.demo.service

import com.gestion_de_pedidos.demo.model.db1.Producto
import com.gestion_de_pedidos.demo.model.db2.EstadoPedido
import com.gestion_de_pedidos.demo.model.db2.Pedido
import com.gestion_de_pedidos.demo.repository.db2.PedidoRepository
import com.gestion_de_pedidos.demo.repository.db1.ProductoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PedidoService(
    private val pedidoRepository: PedidoRepository,
    private val productoRepository: ProductoRepository
) {

    @Transactional
    fun crearPedido(clienteNombre: String, productoIds: List<Long>, cantidadPorProducto: Int): Pedido {
        if (pedidoRepository.existsByClienteNombreAndEstado(clienteNombre, EstadoPedido.PENDIENTE)) {
            throw IllegalArgumentException("El cliente ya tiene un pedido pendiente en curso.")
        }

        val productos = productoIds.map { id ->
            val prod = productoRepository.findById(id)
                .orElseThrow { IllegalArgumentException("Producto con ID $id no existe.") }

            if (prod.stock < cantidadPorProducto) {
                throw IllegalArgumentException("Stock insuficiente para el producto ${prod.nombre}.")
            }
            prod
        }

        productos.forEach { prod ->
            prod.stock -= cantidadPorProducto
            productoRepository.save(prod)
        }

        val codigo = (100000..999999).random().toString()

        val nuevoPedido = Pedido(
            clienteNombre = clienteNombre,
            productoIds = productoIds.toMutableList(),
            cantidad = cantidadPorProducto,
            estado = EstadoPedido.PENDIENTE,
            codigoVerificacion = codigo
        )

        return pedidoRepository.save(nuevoPedido)
    }

    @Transactional
    fun cambiarAEnviado(pedidoId: Long): Pedido {
        val pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow { IllegalArgumentException("Pedido no encontrado.") }

        if (pedido.estado != EstadoPedido.PENDIENTE) {
            throw IllegalStateException("Solo se puede enviar un pedido en estado PENDIENTE.")
        }

        pedido.estado = EstadoPedido.ENVIADO
        return pedidoRepository.save(pedido)
    }

    @Transactional
    fun marcarComoRecibido(pedidoId: Long, codigo: String): Pedido {
        val pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow { IllegalArgumentException("Pedido no encontrado.") }

        if (pedido.estado != EstadoPedido.ENVIADO) {
            throw IllegalStateException("El pedido debe estar en estado ENVIADO para ser recibido.")
        }

        if (pedido.codigoVerificacion != codigo) {
            throw IllegalArgumentException("Código de verificación incorrecto.")
        }

        pedido.estado = EstadoPedido.RECIBIDO
        return pedidoRepository.save(pedido)
    }
}
