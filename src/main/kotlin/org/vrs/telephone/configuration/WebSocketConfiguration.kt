package org.vrs.telephone.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.vrs.telephone.websocket.controller.WebSocketController
import org.vrs.telephone.websocket.service.IdGenerator
import org.vrs.telephone.websocket.service.LineNumberSessionHolder
import org.vrs.telephone.websocket.service.SimpleSequenceIdGenerator
import org.vrs.telephone.websocket.service.SnowFlakeGenerator

private const val SIP_LINE_NUMBER_LISTENER = "/sip/listener/{lineNumber}"

@Configuration
@EnableWebSocket
class WebSocketConfiguration(
    private val lineNumberHolder: LineNumberSessionHolder
) : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(WebSocketController(lineNumberHolder), "/sip/listener/{lineNumber}")
            .setAllowedOrigins("*")
    }
}

@Configuration
class CommonWebSocketConfiguration {
    @Bean
    @Profile("!test")
    fun idGenerator(): IdGenerator = SnowFlakeGenerator()

    @Bean
    @Profile("test")
    fun idSimpleGenerator(): IdGenerator = SimpleSequenceIdGenerator()
}

