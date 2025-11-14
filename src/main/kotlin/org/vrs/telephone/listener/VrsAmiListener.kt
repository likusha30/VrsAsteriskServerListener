package org.vrs.telephone.listener

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import mu.KotlinLogging
import org.asteriskjava.manager.AbstractManagerEventListener
import org.asteriskjava.manager.event.CdrEvent
import org.asteriskjava.manager.event.DialBeginEvent
import org.asteriskjava.manager.event.DialEndEvent
import org.asteriskjava.manager.event.DialEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.manager.event.NewStateEvent
import org.asteriskjava.manager.event.RequestBadFormatEvent
import org.asteriskjava.manager.event.VarSetEvent
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.vrs.telephone.configuration.AMI_LISTENER_COROUTINE_CONTEXT_NAME
import org.vrs.telephone.listener.pipeline.AmiPipeline
import kotlin.coroutines.CoroutineContext

@Component
class VrsAmiListener(
    private val channelEventsFlow: AmiPipeline<NewChannelEvent>,
    private val stateEvents: AmiPipeline<NewStateEvent>,
    private val cdrSaveFlow: AmiPipeline<CdrEvent>,
    private val varSetFlow: AmiPipeline<VarSetEvent>,
    private val dialEventFlow: AmiPipeline<DialEvent>,
    @Qualifier(AMI_LISTENER_COROUTINE_CONTEXT_NAME)
    private val context: CoroutineContext,
) : AbstractManagerEventListener() {

    private val logger = KotlinLogging.logger { }

    override fun handleEvent(event: NewChannelEvent?) {
        event?.also { CoroutineScope(context).launch { channelEventsFlow.start(it) } }
    }

    override fun handleEvent(event: NewStateEvent?) {
        event?.also { CoroutineScope(context).launch { stateEvents.start(it) } }
    }

    override fun handleEvent(event: CdrEvent?) {
        event
            ?.takeIf { it.recordfile.isNotBlank() }
            ?.also { CoroutineScope(context).launch { cdrSaveFlow.start(it) } }
    }

    override fun handleEvent(event: VarSetEvent?) {
        event?.also {
            CoroutineScope(context).launch { varSetFlow.start(it) }
        }
    }

    override fun handleEvent(event: DialEvent?) {
        event?.also {
            CoroutineScope(context).launch { dialEventFlow.start(it) }
        }
    }

    override fun handleEvent(event: DialEndEvent?) {
        event?.also {
            CoroutineScope(context).launch { dialEventFlow.start(it) }
        }
    }

    override fun handleEvent(event: DialBeginEvent?) {
        event?.also {
            CoroutineScope(context).launch { dialEventFlow.start(it) }
        }
    }

    fun handleEvent(event: RequestBadFormatEvent?) {
    }
}