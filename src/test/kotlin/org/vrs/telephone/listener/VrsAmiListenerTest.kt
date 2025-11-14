package org.vrs.telephone.listener

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.commons.io.IOUtils
import org.asteriskjava.manager.event.CdrEvent
import org.asteriskjava.manager.event.DialEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.manager.event.NewStateEvent
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.vrs.telephone.BaseContextInitTest
import org.vrs.telephone.dao.CallHistoryDao
import org.vrs.telephone.json.CdrEventWrapper
import org.vrs.telephone.json.DialEventWrapper
import org.vrs.telephone.json.EchoEvent
import org.vrs.telephone.json.NewChannelEventWrapper
import org.vrs.telephone.json.NewStateEventWrapper
import org.vrs.telephone.listener.service.ActiveCallHolder
import org.vrs.telephone.websocket.service.CallAnsweredMessage
import org.vrs.telephone.websocket.service.LineNumberSessionHolder
import java.nio.charset.StandardCharsets
import java.util.Objects

@Disabled
class VrsAmiListenerTest(
    @Autowired
    private val sut: VrsAmiListener,
    @Autowired
    private val mapper: ObjectMapper,
    @Autowired
    private val sessionHolder: LineNumberSessionHolder,
    @Autowired
    private val callHolder: ActiveCallHolder,
    @Autowired
    private val callHistoryDao: CallHistoryDao,
    @Autowired
    private val jdbcTemplate: NamedParameterJdbcTemplate
) : BaseContextInitTest() {

    @BeforeEach
    fun setup() {
        callHolder.clear()
        sessionHolder.clear()
        jdbcTemplate.update("TRUNCATE TABLE VRS_CALL_SUMMARY", emptyMap<String, Any>())
    }

    @Test
    fun `answered incoming call with web socket notify`() {
        val session = "320".subscribeToTopic()

        mapper
            .readValue(getFileContent("echo/answered-incoming.json"), object : TypeReference<List<EchoEvent>>() {})
            .onEach { sut.dispatch(it) }

        verify(session, times(1)).sendMessage(
            ArgumentMatchers.eq(
                TextMessage(
                    mapper.writeValueAsString(
                        CallAnsweredMessage(
                            callId = 1,
                            callerId = "89608518222"
                        )
                    )
                )
            )
        )

        Assertions.assertNotNull(callHistoryDao.findByAsteriskId("1757153548.452"))
    }

    @Test
    fun `answered outgoing call`() {
        val session = "301".subscribeToTopic()

        mapper
            .readValue(getFileContent("echo/answered-outbound-app.json"), object : TypeReference<List<EchoEvent>>() {})
            .onEach { sut.dispatch(it) }

        session.verifyNoMessageWasSent()

        Assertions.assertNotNull(callHistoryDao.findByAsteriskId("1757304661.869"))
    }

    @Test
    fun `answered internal call`() {
        val session302 = "302".subscribeToTopic()
        val session910 = "910".subscribeToTopic()

        mapper
            .readValue(getFileContent("echo/answered-internal.json"), object : TypeReference<List<EchoEvent>>() {})
            .onEach { sut.dispatch(it) }

        session302.verifyNoMessageWasSent()
        session910.verifyNoMessageWasSent()

        Assertions.assertNull(callHistoryDao.findByAsteriskId("1757304661.869"))
    }

    private fun VrsAmiListener.dispatch(echoEvent: EchoEvent) {
        val payload = echoEvent.payload
        when (payload) {
            is CdrEventWrapper -> this.handleEvent(payload as CdrEvent)
            is DialEventWrapper -> this.handleEvent(payload as DialEvent)
            is NewChannelEventWrapper -> this.handleEvent(payload as NewChannelEvent)
            is NewStateEventWrapper -> this.handleEvent(payload as NewStateEvent)
        }
    }

    private fun getFileContent(path: String) = run {
        IOUtils.toString(
            Objects.requireNonNull(
                ClassLoader.getSystemResourceAsStream(path)
            ),
            StandardCharsets.UTF_8
        ).trim { it <= ' ' }
    }

    private fun WebSocketSession.verifyNoMessageWasSent() {
        verify(this, times(0)).sendMessage(ArgumentMatchers.any(TextMessage::class.java))
    }

    private fun String.subscribeToTopic(): WebSocketSession {
        val session: WebSocketSession = mock()
        whenever(session.isOpen).thenReturn(true)
        sessionHolder.register(this, session)
        return session
    }
}