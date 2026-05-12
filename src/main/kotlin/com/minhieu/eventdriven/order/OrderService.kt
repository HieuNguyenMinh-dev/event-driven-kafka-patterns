package com.minhieu.eventdriven.order

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Repository
interface OrderJpaRepository : JpaRepository<Order, String>

/**
 * Order service that creates orders and publishes domain events.
 * The domain event triggers the outbox listener (same transaction).
 */
@Service
class OrderService(
    private val orderRepository: OrderJpaRepository,
    private val eventPublisher: ApplicationEventPublisher
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createOrder(customerId: String, productName: String, quantity: Int, unitPrice: Double): Order {
        log.info("Creating order for customer: $customerId")

        val order = Order(
            customerId = customerId,
            productName = productName,
            quantity = quantity,
            unitPrice = unitPrice
        )

        val savedOrder = orderRepository.save(order)
        log.info("Order saved with id: ${savedOrder.id}")

        // Publish domain event — OutboxEventListener will intercept this
        // BEFORE_COMMIT, writing to outbox in the same transaction
        val event = OrderCreatedEvent(
            orderId = savedOrder.id,
            customerId = savedOrder.customerId,
            productName = savedOrder.productName,
            quantity = savedOrder.quantity,
            unitPrice = savedOrder.unitPrice,
            totalPrice = savedOrder.totalPrice()
        )
        eventPublisher.publishEvent(event)
        log.info("OrderCreatedEvent published for order: ${savedOrder.id}")

        return savedOrder
    }

    fun getOrder(id: String): Order? = orderRepository.findById(id).orElse(null)

    fun getAllOrders(): List<Order> = orderRepository.findAll()
}
