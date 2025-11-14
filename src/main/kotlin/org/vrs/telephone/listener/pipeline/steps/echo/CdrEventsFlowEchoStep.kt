package org.vrs.telephone.listener.pipeline.steps.echo

import org.asteriskjava.manager.event.CdrEvent
import org.springframework.stereotype.Component
import org.vrs.telephone.listener.service.EchoLogger
import java.time.Clock

@Component
class CdrEventsFlowEchoStep(echoLogger: EchoLogger, clock: Clock) : BaseFlowEchoStep<CdrEvent>(echoLogger = echoLogger, clock = clock)