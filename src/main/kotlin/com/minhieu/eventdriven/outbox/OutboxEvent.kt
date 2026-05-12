package com.minhieu.eventdriven.outbox

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

enum class OutboxStatus {
    PENDING, PUBLISHED, FAILED
}

/**
 * Outbox table entity. Each row represents a domain event that needs to be
 * published to Kafka. Written in the same DB transaction as the business data.
 */
@Entity
@Table(name = "outbox_events")
data class OutboxEvent(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false)
    val aggregateType: String,

    @Column(nullable = false)
    val aggregateId: String,

    @Column(nullable = false)
    val eventType: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val payload: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OutboxStatus = OutboxStatus.PENDING,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    var publishedAt: LocalDateTime? = null
)
