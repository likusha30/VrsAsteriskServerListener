package org.vrs.telephone.configuration

import jakarta.annotation.PostConstruct
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.util.TimeZone

@Configuration
class CommonConfiguration {
    @PostConstruct
    fun init() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @Bean
    fun defaultClock(): Clock = Clock.systemUTC()
}