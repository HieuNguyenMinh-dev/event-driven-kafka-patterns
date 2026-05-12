package com.minhieu.eventdriven.order

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class CreateOrderRequest(
    val customerId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double
)

data class OrderResponse(
    val id: String,
    val customerId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val status: OrderStatus
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = order.id,
            customerId = order.customerId,
            productName = order.productName,
            quantity = order.quantity,
            unitPrice = order.unitPrice,
            totalPrice = order.totalPrice(),
            status = order.status
        )
    }
}

@RestController
@RequestMapping("/api/orders")
class OrderController(private val orderService: OrderService) {

    @PostMapping
    fun createOrder(@RequestBody request: CreateOrderRequest): ResponseEntity<OrderResponse> {
        val order = orderService.createOrder(
            customerId = request.customerId,
            productName = request.productName,
            quantity = request.quantity,
            unitPrice = request.unitPrice
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order))
    }

    @GetMapping("/{id}")
    fun getOrder(@PathVariable id: String): ResponseEntity<OrderResponse> {
        val order = orderService.getOrder(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(OrderResponse.from(order))
    }

    @GetMapping
    fun getAllOrders(): ResponseEntity<List<OrderResponse>> {
        val orders = orderService.getAllOrders().map { OrderResponse.from(it) }
        return ResponseEntity.ok(orders)
    }
}
