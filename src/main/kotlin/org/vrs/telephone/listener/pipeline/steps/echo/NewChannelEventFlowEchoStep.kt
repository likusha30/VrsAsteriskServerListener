package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.NewChannelEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

@Component
class NewChannelEventFlowEchoStep(echoLogger: EchoLogger, clock: Clock) :
    BaseFlowEchoStep<NewChannelEvent>(echoLogger = echoLogger, clock = clock)