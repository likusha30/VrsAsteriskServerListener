package org.vrs.telephone.listener.pipeline.steps.cdr

import org.asteriskjava.manager.event.CdrEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.ActiveCallHolder

@Component
class CdrEventsFlowEntryPointStep(
    private val callHolder: ActiveCallHolder,
) : AmiPipelineSubStep<CdrEvent> {
    override fun canStart(event: CdrEvent): Boolean = true

    override fun map(context: PipelineContext<CdrEvent>) {
        val event = context.event
        event
            .let { callHolder.extract(it.uniqueId) }
            ?.also { call -> call.addSummary(event) }
    }
}