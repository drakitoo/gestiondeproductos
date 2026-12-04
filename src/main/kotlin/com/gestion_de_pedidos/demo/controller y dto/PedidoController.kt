package com.gestion_de_pedidos.demo.controller

import com.gestion_de_pedidos.demo.model.db2.Pedido
import com.gestion_de_pedidos.demo.service.PedidoService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class CrearPedidoRequest(
    val clienteNombre: String,
    val productoIds: List<Long>,
    val cantidad: Int
)

data class ConfirmarRecepcionRequest(
    val codigoVerificacion: String
)

@RestController
@RequestMapping("/api/pedidos")
class PedidoController(
    private val pedidoService: PedidoService
) {

    @PostMapping
    fun crearPedido(@RequestBody request: CrearPedidoRequest): ResponseEntity<Any> {
        return try {
            val pedido = pedidoService.crearPedido(
                request.clienteNombre,
                request.productoIds,
                request.cantidad
            )
            ResponseEntity.ok(pedido)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    @PutMapping("/{id}/enviar")
    fun enviarPedido(@PathVariable id: Long): ResponseEntity<Any> {
        return try {
            val pedido = pedidoService.cambiarAEnviado(id)
            ResponseEntity.ok(pedido)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    @PutMapping("/{id}/recibir")
    fun recibirPedido(
        @PathVariable id: Long,
        @RequestBody request: ConfirmarRecepcionRequest
    ): ResponseEntity<Any> {
        return try {
            val pedido = pedidoService.marcarComoRecibido(id, request.codigoVerificacion)
            ResponseEntity.ok(pedido)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }
}
