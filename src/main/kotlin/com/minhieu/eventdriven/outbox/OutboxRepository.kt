package com.minhieu.eventdriven.outbox

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OutboxRepository : JpaRepository<OutboxEvent, String> {
    fun findByStatus(status: OutboxStatus): List<OutboxEvent>
}
