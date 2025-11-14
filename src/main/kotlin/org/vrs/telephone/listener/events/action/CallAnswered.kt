package org.vrs.telephone.listener.events.action

import org.vrs.telephone.listener.events.CallAction
import org.vrs.telephone.listener.events.CallActionStatus
import java.time.Instant

data class CallAnswered(
    val id: String,
    val extension: String,
    val eventTime: Instant,
    val status: CallActionStatus = CallActionStatus.ANSWERED
) : CallAction {
    override fun status(): CallActionStatus = status
    override fun eventTime(): Instant = eventTime
}
