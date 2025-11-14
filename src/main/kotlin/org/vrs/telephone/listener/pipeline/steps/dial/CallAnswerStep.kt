package org.vrs.telephone.listener.pipeline.steps.dial

import org.asteriskjava.manager.event.DialEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.events.action.CallAnswered
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.service.ActiveCallHolder
import org.vrs.telephone.websocket.service.WebsocketNotifier
import java.time.Clock

@Component
class CallAnswerStep(
    private val callHolder: ActiveCallHolder,
    private val clock: Clock,
    private val notifier: WebsocketNotifier,
) : AmiPipelineSubStep<DialEvent> {
    override fun canStart(event: DialEvent): Boolean =
        event.subEvent.equals(DialEvent.SUBEVENT_END)
            && event.dialStatus.equals(DialEvent.DIALSTATUS_ANSWER)
            && event.connectedLineNum.isNullOrBlank().not()

    override fun map(context: PipelineContext<DialEvent>) {
        val event = context.event
        callHolder
            .extract(event.uniqueId)
            ?.also {
                it.addEvent(
                    CallAnswered(
                        id = event.uniqueId,
                        extension = event.connectedLineNum,
                        eventTime = clock.instant()
                    )
                )
            }
            ?.also { call ->
                takeIf { event.isIncomingCall() }
                    ?.also {
                        notifier.notifyCallAnswered(
                            callerId = event.callerIdNum,
                            extension = event.connectedLineNum,
                            callId = call.vrsId)
                    }
            }
    }

    private fun DialEvent.isIncomingCall() = this.channel.startsWith(Constants.TRUNK_CHANNEL_PREFIX.strValue)
}