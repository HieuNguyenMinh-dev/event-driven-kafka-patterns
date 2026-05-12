package com.minhieu.eventdriven.outbox

import com.fasterxml.jackson.databind.ObjectMapper
import com.minhieu.eventdriven.order.OrderCreatedEvent
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

/**
 * Listens for domain events and saves them to the outbox table.
 * Uses @TransactionalEventListener with BEFORE_COMMIT to ensure the outbox entry
 * is written in the SAME transaction as the business data.
 */
@Component
class OutboxEventListener(
    private val outboxRepository: OutboxRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    fun onOrderCreated(event: OrderCreatedEvent) {
        log.info("Saving OrderCreatedEvent to outbox for order: ${event.orderId}")

        val outboxEvent = OutboxEvent(
            aggregateType = "Order",
            aggregateId = event.orderId,
            eventType = "ORDER_CREATED",
            payload = objectMapper.writeValueAsString(event)
        )

        outboxRepository.save(outboxEvent)
        log.info("Outbox event saved with id: ${outboxEvent.id}")
    }
}
