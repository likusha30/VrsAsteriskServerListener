package org.vrs.telephone.configuration

import org.asteriskjava.manager.ManagerConnectionFactory
import org.asteriskjava.manager.ManagerEventListener
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.vrs.telephone.listener.AsteriskManagerConnectionDecorator
import org.vrs.telephone.listener.FakeManagerConnection

@Configuration
class AsteriskProductionConfiguration {
    @Bean
    @ConditionalOnProperty("vrs.asterisk.enable", havingValue = "true", matchIfMissing = false)
    fun asteriskManagerConnectionDecorator(
        @Value("\${vrs.asterisk.server.host:}") host: String,
        @Value("\${vrs.asterisk.server.credential.user:}") user: String,
        @Value("\${vrs.asterisk.server.credential.password:}") password: String,
        listeners: List<ManagerEventListener>) = ManagerConnectionFactory(host, user, password)
        .createManagerConnection()
        .let {  AsteriskManagerConnectionDecorator(it, listeners) }

    @Bean
    @ConditionalOnProperty("vrs.asterisk.enable", havingValue = "false", matchIfMissing = true)
    fun fakeAsteriskManagerConnectionDecorator(listeners: List<ManagerEventListener>)
        = AsteriskManagerConnectionDecorator(FakeManagerConnection(), listeners)
}
