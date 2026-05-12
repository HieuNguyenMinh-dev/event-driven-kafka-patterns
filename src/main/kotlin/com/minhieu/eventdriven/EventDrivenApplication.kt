package com.minhieu.eventdriven

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class EventDrivenApplication

fun main(args: Array<String>) {
    runApplication<EventDrivenApplication>(*args)
}
