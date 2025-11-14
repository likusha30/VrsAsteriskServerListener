package org.vrs.telephone.websocket.controller

import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.PongMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.AbstractWebSocketHandler
import org.vrs.telephone.websocket.service.LineNumberSessionHolder

class WebSocketController(
    private val lineNumberHolder: LineNumberSessionHolder,
) : AbstractWebSocketHandler() {

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        lineNumberHolder.unregister(session)
    }

    override fun afterConnectionEstablished(session: WebSocketSession) {
        lineNumberHolder.register(session)
    }

    override fun handlePongMessage(session: WebSocketSession, message: PongMessage) {
        lineNumberHolder.refresh(session)
    }
}