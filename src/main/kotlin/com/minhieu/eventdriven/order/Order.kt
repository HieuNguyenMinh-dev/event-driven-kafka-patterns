package com.minhieu.eventdriven.order

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

enum class OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED
}

/**
 * Order JPA entity.
 */
@Entity
@Table(name = "orders")
data class Order(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false)
    val customerId: String,

    @Column(nullable = false)
    val productName: String,

    @Column(nullable = false)
    val quantity: Int,

    @Column(nullable = false)
    val unitPrice: Double,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OrderStatus = OrderStatus.PENDING,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun totalPrice(): Double = quantity * unitPrice
}
