package org.vrs.telephone.api.service

import org.asteriskjava.manager.ManagerConnection
import org.asteriskjava.manager.action.OriginateAction
import org.springframework.stereotype.Service
import org.vrs.telephone.api.controller.dto.ExternalCallResponse
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.service.VrsCallFactory
import java.time.Duration

private val ANSWER_TIMEOUT: Duration = Duration.ofSeconds(30)
private val MANAGER_TIMEOUT: Duration = Duration.ofSeconds(5)

@Service
class CallService(
    private val manager: ManagerConnection,
    private val callFactory: VrsCallFactory,
) {
    fun doCall(destination: String, lineNumber: String): ExternalCallResponse = callFactory.createVariable(
        callerId = lineNumber,
        destinationId = destination
    )
        .also {
            val ss = manager.sendAction(
                OriginateAction()
                    .apply {
                        context = "${Constants.EXTENSION_PREFIX.strValue}${lineNumber}"
                        channel = "${Constants.CHANNEL_PREFIX.strValue}/${lineNumber}"
                        callerId = destination
                        exten = destination
                        priority = 1
                        timeout = ANSWER_TIMEOUT.toMillis()
                        variables = mutableMapOf(Constants.CALL_VARIABLE_NAME.strValue to it.vrsCallId.toString())
                    },
                ANSWER_TIMEOUT.toMillis()
            )
        }
        .let { ExternalCallResponse(callId = it.vrsCallId) }
}
