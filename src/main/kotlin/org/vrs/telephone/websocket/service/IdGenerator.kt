package org.vrs.telephone.websocket.service

interface IdGenerator {
    fun nextId(): Long
}