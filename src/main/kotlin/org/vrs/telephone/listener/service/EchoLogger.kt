package org.vrs.telephone.listener.service

import com.fasterxml.jackson.databind.ObjectMapper
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.vrs.telephone.json.EchoEvent

@Component
class EchoLogger(
    private val objectMapper: ObjectMapper,
    @Value("\${vrs.listener.batch-size:100}")
    private val batchSize: Int
) {
    private val log = KotlinLogging.logger { }

    private val events: MutableList<EchoEvent> = mutableListOf()

    fun add(event: EchoEvent) {
            events.add(event)
            if ( events.size == batchSize) {
                write()
                events.clear()
            }
    }

    private fun write() {
        log.info("Register new batch=${objectMapper.writeValueAsString(events)}")
    }
}