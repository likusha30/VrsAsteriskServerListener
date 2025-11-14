package org.vrs.telephone.listener.pipeline.steps.state

import org.asteriskjava.manager.event.NewStateEvent
import org.asteriskjava.util.AstState
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.events.action.EndCall
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.ActiveCallHolder
import java.time.Clock

@Component
class CallFinishStep(
    private val callHolder: ActiveCallHolder,
    private val clock: Clock
) : AmiPipelineSubStep<NewStateEvent> {
    override fun canStart(event: NewStateEvent): Boolean =
        event.channelState == AstState.AST_STATE_DOWN
            && event.channel.startsWith(Constants.TRUNK_CHANNEL_PREFIX.strValue)

    override fun map(context: PipelineContext<NewStateEvent>) {
        context
            .event
            .let { callHolder.extract(it.linkedId) }
            ?.addEvent(
                EndCall(eventTime = clock.instant())
            )
    }
}