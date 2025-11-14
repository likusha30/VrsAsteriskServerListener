package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.NewStateEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

@Component
class NewStateEventFlowEchoStep(echoLogger: EchoLogger, clock: Clock) :
    BaseFlowEchoStep<NewStateEvent>(echoLogger = echoLogger, clock = clock)