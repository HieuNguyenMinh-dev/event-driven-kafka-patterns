package com.minhieu.eventdriven.outbox

import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * Scheduled poller that reads PENDING outbox events and publishes them to Kafka.
 * This is the "relay" component of the Outbox Pattern.
 * Runs independently — if Kafka is down, events remain PENDING and will be retried.
 */
@Component
class OutboxPublisher(
    private val outboxRepository: OutboxRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {
    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        const val ORDER_EVENTS_TOPIC = "order-events"
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    fun publishPendingEvents() {
        val pendingEvents = outboxRepository.findByStatus(OutboxStatus.PENDING)

        if (pendingEvents.isEmpty()) {
            return
        }

        log.info("Found ${pendingEvents.size} pending outbox event(s) to publish")

        pendingEvents.forEach { event ->
            try {
                kafkaTemplate.send(ORDER_EVENTS_TOPIC, event.aggregateId, event.payload)
                    .whenComplete { result, ex ->
                        if (ex != null) {
                            log.error("Failed to publish outbox event ${event.id}: ${ex.message}")
                        } else {
                            log.info("Published outbox event ${event.id} to topic $ORDER_EVENTS_TOPIC " +
                                    "partition ${result.recordMetadata.partition()} offset ${result.recordMetadata.offset()}")
                        }
                    }

                event.status = OutboxStatus.PUBLISHED
                event.publishedAt = LocalDateTime.now()
                outboxRepository.save(event)
            } catch (ex: Exception) {
                log.error("Error processing outbox event ${event.id}", ex)
                event.status = OutboxStatus.FAILED
                outboxRepository.save(event)
            }
        }
    }
}
