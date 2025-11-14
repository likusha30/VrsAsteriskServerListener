package org.vrs.telephone.listener.pipeline.steps.varSet

import org.asteriskjava.manager.event.VarSetEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.VrsCallFactory

@Component
class VarSetStep(
    private val callFactory: VrsCallFactory,
) : AmiPipelineSubStep<VarSetEvent> {
    override fun canStart(event: VarSetEvent): Boolean =
        event.variable.equals(Constants.CALL_VARIABLE_NAME.strValue)

    override fun map(context: PipelineContext<VarSetEvent>) {
        context.event.also {
            callFactory.createAndHold(
                linkedId = it.linkedId,
                vrsId = it.value.toLong()
            )
        }
    }
}