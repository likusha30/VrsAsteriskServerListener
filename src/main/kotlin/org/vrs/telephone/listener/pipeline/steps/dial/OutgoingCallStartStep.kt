package org.vrs.telephone.listener.pipeline.steps.dial

import org.asteriskjava.manager.event.DialEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.VrsCallFactory

@Component
class OutgoingCallStartStep(
    private val callFactory: VrsCallFactory
) : AmiPipelineSubStep<DialEvent> {
    override fun canStart(event: DialEvent): Boolean =
        event.subEvent.equals(DialEvent.SUBEVENT_BEGIN)
            && event.destination.startsWith(Constants.TRUNK_CHANNEL_PREFIX.strValue)


    override fun map(context: PipelineContext<DialEvent>): Unit = context.event
        .let { callFactory.createIfNotExistAndHold(it) }
}