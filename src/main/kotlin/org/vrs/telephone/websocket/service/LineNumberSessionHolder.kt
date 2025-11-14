package org.vrs.telephone.websocket.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.web.socket.PingMessage
import org.springframework.web.socket.WebSocketSession
import org.vrs.telephone.configuration.WEBSOCKET_SESSION_PING_COROUTINE_CONTEXT_NAME
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.CoroutineContext

private const val COUNT_PING_COUNT = 5L
private const val PING_SECOND_DELAY = 15L

@Service
class LineNumberSessionHolder(
    private val clock: Clock,
    @Qualifier(WEBSOCKET_SESSION_PING_COROUTINE_CONTEXT_NAME)
    private val context: CoroutineContext,
) {
    private val log = KotlinLogging.logger { }
    private val lineNumberToSession = ConcurrentHashMap<String, WebSocketSessionDecorator>()

    private val lineNumberExtractor: (WebSocketSession) -> String? = { session ->
        session.uri
            ?.path
            ?.split("/")
            ?.lastOrNull()
    }

    fun getSession(lineNumber: String): WebSocketSession? = lineNumberToSession[lineNumber]
        ?.session
        ?.takeIf { it.isOpen }

    fun register(session: WebSocketSession) =
        lineNumberExtractor.invoke(session)
            ?.also { register(it, session) }

    fun register(lineNumber: String, session: WebSocketSession) = also {
        lineNumberToSession[lineNumber] = WebSocketSessionDecorator(
            session = session,
            lineNumber = lineNumber,
            clock = clock,
            context = context,
            delay = Duration.ofSeconds(PING_SECOND_DELAY),
            onSessionCloseListener = { lineNumber -> lineNumberToSession.remove(lineNumber) }
        )
    }.also { log.debug { "Websocket session for line=${lineNumber} was created" } }

    fun unregister(session: WebSocketSession) =
        lineNumberExtractor.invoke(session)
            ?.also {
                lineNumberToSession.remove(it)
            }
            ?.also {
                log.debug { "Websocket session for line=${it} was destroyed" }
            }

    fun refresh(session: WebSocketSession) =
        lineNumberExtractor.invoke(session)
            ?.takeIf { lineNumberToSession.containsKey(it) }
            ?.let {
                it to lineNumberToSession[it]
            }
            ?.also { (_, session) -> session!!.refresh() }

    fun clear() = lineNumberToSession.clear()
}

class WebSocketSessionDecorator(
    val session: WebSocketSession,
    val lineNumber: String,
    private val clock: Clock,
    private val context: CoroutineContext,
    private val delay: Duration,
    private val onSessionCloseListener: (lineNumber: String) -> Unit,
) {
    private var updatedAt: Instant = clock.instant()
    private var log = KotlinLogging.logger { }

    init {
        sendPing()
    }

    fun refresh() {
        updatedAt = clock.instant()
        sendPing()
    }

    private fun sendPing() {
        CoroutineScope(context).launch {
            if (session.isOpen.not()) {
                onSessionCloseListener.invoke(lineNumber)
                log.debug { "Session=${lineNumber} is closed, ping not send" }
                return@launch
            }
            if (Duration.between(updatedAt, clock.instant()) > delay.multipliedBy(COUNT_PING_COUNT)) {
                session.close()
                onSessionCloseListener.invoke(lineNumber)
                log.debug { "Session=${lineNumber} was closed after $COUNT_PING_COUNT pings" }
                return@launch
            }
            delay(delay.toMillis())
            session.sendMessage(PingMessage())
        }
    }
}