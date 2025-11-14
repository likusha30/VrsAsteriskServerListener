package org.vrs.telephone.listener.events

import org.vrs.telephone.listener.call.CallDirection
import java.time.Duration
import java.time.Instant

data class SummaryEvent(
    val vrsId: Long,
    val asteriskId: String,
    val direction: CallDirection,
    val callerId: String,
    val destinationId: String,
    val duration: Duration,
    val recordFileName: String,
    val startedAt: Instant,
    val finishedAt: Instant,
    val answeredAt: Instant?,

)
