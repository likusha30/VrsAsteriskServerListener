package org.vrs.telephone.configuration

import com.google.common.util.concurrent.ThreadFactoryBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.concurrent.ConcurrentTaskScheduler
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.ThreadFactory

@Configuration
@EnableScheduling
class SchedulingConfiguration {
    @Bean
    fun taskScheduler(): TaskScheduler =
        ConcurrentTaskScheduler(
            ScheduledThreadPoolExecutor(
                20,
                threadFactory("scheduler-thread-%d"),
            ),
        )

    private fun threadFactory(nameFormat: String): ThreadFactory = ThreadFactoryBuilder().setNameFormat(nameFormat).build()
}