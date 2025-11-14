package org.vrs.telephone.websocket.service

import com.fasterxml.jackson.databind.ObjectMapper
import mu.KotlinLogging
import org.springframework.stereotype.Component
import org.springframework.web.socket.TextMessage

@Component
class WebsocketNotifier(
    private val sessionHolder: LineNumberSessionHolder,
    private val mapper: ObjectMapper
) {
    private val log = KotlinLogging.logger { }

    fun notifyCallAnswered(callerId: String, extension: String, callId: Long) =
        sessionHolder
            .getSession(extension)
            ?.sendMessage(
                TextMessage(
                    mapper.writeValueAsString(
                        CallAnsweredMessage(
                            callId = callId,
                            callerId = callerId
                        )
                    )
                )
            )
            ?.let {
                log.debug {
                    "Call answered message was sent successfully for line=${extension} callId=${callId} callerId=${callerId}"
                }
            }
            ?: let {
                log.debug {
                    "Call answered message was lost for line=${extension} callId=${callId} callerId=${callerId}"
                }
            }
}

data class CallAnsweredMessage(
    val callId: Long,
    val callerId: String
)


