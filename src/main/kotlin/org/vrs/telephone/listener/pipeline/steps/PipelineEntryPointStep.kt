package org.vrs.telephone.listener.pipeline.steps

import org.asteriskjava.manager.event.ManagerEvent
import org.vrs.telephone.listener.pipeline.AmiPipelineStep
import org.vrs.telephone.listener.pipeline.PipelineContext

class PipelineEntryPointStep<T: ManagerEvent>(
    private val subPipes: List<AmiPipelineSubStep<T>>
) : AmiPipelineStep<T> {
    override fun map(context: PipelineContext<T>) {
        context
            .event
            .let { ev -> subPipes.firstOrNull { it.canStart(ev) } }
            ?.also { it.map(context) }
    }
}