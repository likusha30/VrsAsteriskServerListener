package org.vrs.telephone.websocket.service

import java.util.concurrent.atomic.AtomicLong

class SimpleSequenceIdGenerator() : IdGenerator {
    private val sequence = AtomicLong(0)

    override fun nextId(): Long = sequence.incrementAndGet()
}