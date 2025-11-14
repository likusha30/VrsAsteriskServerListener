package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.DialEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

@Component
class DialEventEchoFlowStep(echoLogger: EchoLogger, clock: Clock) :
    BaseFlowEchoStep<DialEvent>(echoLogger = echoLogger, clock = clock)