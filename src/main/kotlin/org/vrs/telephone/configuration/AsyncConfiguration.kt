package org.vrs.telephone.configuration

import com.google.common.util.concurrent.ThreadFactoryBuilder
import kotlinx.coroutines.asCoroutineDispatcher
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.core.task.SyncTaskExecutor
import org.vrs.telephone.configuration.concurent.VrsForkJoinWorkerThreadFactory
import java.util.concurrent.Executors
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.ThreadFactory

const val AMI_LISTENER_COROUTINE_CONTEXT_NAME = "amiListenerCoroutineContext"
const val WEBSOCKET_SESSION_PING_COROUTINE_CONTEXT_NAME = "webSocketSessionPingCoroutineContext"

@Configuration
class AsyncConfiguration {
    @Bean
    @Qualifier(AMI_LISTENER_COROUTINE_CONTEXT_NAME)
    @Profile("!test")
    fun amiListenerCoroutineContext(@Value("\${vrs.listener.executor-pool-size:5}") threadCount: Int) = Executors
        .newFixedThreadPool(threadCount, threadFactory("vrs-ami-thread-%d"))
        .asCoroutineDispatcher()

    @Bean
    @Qualifier(WEBSOCKET_SESSION_PING_COROUTINE_CONTEXT_NAME)
    @Profile("!test")
    fun webSocketSessionPingCoroutineContext(@Value("\${vrs.websocket.executor-pool-size:5}") threadCount: Int) = ForkJoinPool(
        threadCount,
        VrsForkJoinWorkerThreadFactory(
            namePrefix = "vrs-websocket-ping-thread"
        ),
        null,
        true
    ).asCoroutineDispatcher()

    @Bean
    @Qualifier(AMI_LISTENER_COROUTINE_CONTEXT_NAME)
    @Profile("test")
    fun singleAmiListenerCoroutineContext() = SyncTaskExecutor()
        .asCoroutineDispatcher()


    @Bean
    @Qualifier(WEBSOCKET_SESSION_PING_COROUTINE_CONTEXT_NAME)
    @Profile("test")
    fun testWebSocketSessionPingCoroutineContext() = ForkJoinPool(
        1,
        VrsForkJoinWorkerThreadFactory(
            namePrefix = "vrs-websocket-ping-thread"
        ),
        null,
        false
    ).asCoroutineDispatcher()

    private fun threadFactory(nameFormat: String): ThreadFactory = ThreadFactoryBuilder()
        .setNameFormat(nameFormat)
        .build()
}