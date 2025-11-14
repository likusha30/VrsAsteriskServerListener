package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.VarSetEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

@Component
class VarSetEventEchoFlowStep(echoLogger: EchoLogger, clock: Clock) :
    BaseFlowEchoStep<VarSetEvent>(echoLogger = echoLogger, clock = clock)