package com.minhieu.eventdriven.order

import java.time.LocalDateTime

/**
 * Domain event published when an order is successfully created.
 * This is a Spring ApplicationEvent used with @TransactionalEventListener.
 */
data class OrderCreatedEvent(
    val orderId: String,
    val customerId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val occurredAt: LocalDateTime = LocalDateTime.now()
)
