package org.vrs.telephone.configuration.concurent

import java.util.concurrent.ForkJoinPool
import java.util.concurrent.ForkJoinWorkerThread
import java.util.concurrent.atomic.AtomicLong

class VrsForkJoinWorkerThreadFactory(
    private val namePrefix: String
) : ForkJoinPool.ForkJoinWorkerThreadFactory {
    private val threadNumber = AtomicLong(1)

    override fun newThread(pool: ForkJoinPool): ForkJoinWorkerThread =
        ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool)
            .apply {
                this.contextClassLoader = javaClass.classLoader
                this.name = namePrefix + "-" + this.poolIndex + "-" + threadNumber.getAndIncrement()
            }
}