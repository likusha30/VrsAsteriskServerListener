package org.vrs.telephone.listener.pipeline

import org.asteriskjava.manager.event.ManagerEvent

class AmiPipeline<T : ManagerEvent>(
    private val step: AmiPipelineStep<T>
) {
    fun start(event: T) {
        val context = PipelineContext(event = event)
        step.map(context)
    }
}