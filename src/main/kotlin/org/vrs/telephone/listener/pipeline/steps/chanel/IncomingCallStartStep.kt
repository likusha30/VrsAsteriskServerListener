package org.vrs.telephone.listener.pipeline.steps.chanel

import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.util.AstState
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.VrsCallFactory

@Component
class IncomingCallStartStep(
    private val callFactory: VrsCallFactory
) : AmiPipelineSubStep<NewChannelEvent> {
    override fun canStart(event: NewChannelEvent): Boolean =
        event.channelState.equals(AstState.AST_STATE_RING)
            && event.channel.startsWith(Constants.TRUNK_CHANNEL_PREFIX.strValue)
            && event.context.startsWith(Constants.CALL_IN_TRUNK_PREFIX.strValue)

    override fun map(context: PipelineContext<NewChannelEvent>): Unit = context.event.let { callFactory.createAndHold(it) }
}