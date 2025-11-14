package org.vrs.telephone.listener.call

import org.asteriskjava.manager.event.CdrEvent
import org.vrs.telephone.listener.events.CallAction
import org.vrs.telephone.listener.events.CallActionStatus
import org.vrs.telephone.listener.events.SummaryEvent
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Date

data class VrsCall(
    val vrsId: Long,
    val asteriskId: String,
    val direction: CallDirection,
    val callerId: String,
    val destinationId: String = "",
    val createdAt: Instant,
    val callEndCallback: (call: VrsCall) -> Unit,
    private val actions: MutableMap<CallActionStatus, MutableList<CallAction>> = mutableMapOf(),
    private val recordFileNames: MutableList<String> = mutableListOf(),
    private val summaryEvents: MutableList<SummaryEvent> = mutableListOf()
) {
    fun addEvent(event: CallAction) {
        actions
            .compute(event.status()) { _, value -> (value ?: mutableListOf()) }
            ?.add(event)

        if (actions.containsKey(CallActionStatus.FINISHED)
            && actions.containsKey(CallActionStatus.ANSWERED).not()
        ) {
            finishCall(toSummary(event.eventTime()))
        }
    }

    fun addSummary(event: CdrEvent) {
        finishCall(event.toSummary())
    }

    fun getSummary(): SummaryEvent? = summaryEvents.firstOrNull()

    private fun finishCall(summary: SummaryEvent) {
        summaryEvents.add(summary)
        callEndCallback.invoke(this)
    }

    private fun toSummary(finishedAt: Instant) = SummaryEvent(
        vrsId = vrsId,
        asteriskId = asteriskId,
        recordFileName = "",
        direction = direction,
        callerId = callerId,
        destinationId = destinationId,
        duration = Duration.ZERO,
        startedAt = createdAt,
        finishedAt = finishedAt,
        answeredAt = null
    )

    private fun CdrEvent.toSummary() = SummaryEvent(
        vrsId = vrsId,
        asteriskId = this.uniqueId,
        recordFileName = this.recordfile,
        direction = this.userField
            .takeIf { it.isNotBlank() }
            ?.let { CallDirection.of(it) }
            ?: CallDirection.UNKNOWN,
        callerId = this.src,
        destinationId = this.destination,
        duration = Duration.ofSeconds(this.duration.toLong()),
        startedAt = this.answerTimeAsDate.getUtcFromAmiEvent(),
        answeredAt = this.answerTimeAsDate?.getUtcFromAmiEvent(),
        finishedAt = this.endTimeAsDate.getUtcFromAmiEvent()
    )

    private fun Date.getUtcFromAmiEvent(): Instant =
        OffsetDateTime.ofInstant(this.toInstant(), ZoneOffset.ofHours(0))
            .toLocalDateTime()
            .toInstant(ZoneOffset.ofHours(3))
}