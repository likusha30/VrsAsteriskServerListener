package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.ManagerEvent
import org.vrs.telephone.json.EchoEvent
import org.vrs.telephone.listener.pipeline.AmiPipelineStep
import org.vrs.telephone.listener.pipeline.PipelineContext
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

abstract class BaseFlowEchoStep<T : ManagerEvent>(
    private val echoLogger: EchoLogger,
    private val clock: Clock,
) : AmiPipelineStep<T> {
    private fun T.toEchoEvent(): EchoEvent = EchoEvent(
        timestamp = clock.instant(),
        payload = this
    )

    override fun map(context: PipelineContext<T>) {
        context
            .event
            .toEchoEvent()
            .let { echoLogger.add(it) }
    }
}