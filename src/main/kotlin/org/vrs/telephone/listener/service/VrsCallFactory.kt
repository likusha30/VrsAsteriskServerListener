package org.vrs.telephone.listener.service

import org.asteriskjava.manager.event.DialEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.springframework.stereotype.Service
import org.vrs.telephone.dao.CallHistoryDao
import org.vrs.telephone.listener.Constants
import org.vrs.telephone.listener.call.CallDirection
import org.vrs.telephone.listener.call.CallStartVariable
import org.vrs.telephone.listener.call.VrsCall
import org.vrs.telephone.websocket.service.IdGenerator
import java.time.Clock
import java.time.Duration

private val MIN_CALL_DURATION = Duration.ofMillis(200)

@Service
class VrsCallFactory(
    private val callHolder: ActiveCallHolder,
    private val callHistoryDao: CallHistoryDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator
) {
    fun createAndHold(event: NewChannelEvent) = VrsCall(
        direction =
            if (event.channel.startsWith(Constants.TRUNK_CHANNEL_PREFIX.strValue)) CallDirection.INBOUND
            else CallDirection.OUTBOUND,
        asteriskId = event.linkedid,
        callerId = event.callerIdNum,
        createdAt = clock.instant(),
        vrsId = idGenerator.nextId(),
        callEndCallback = this::onCallFinish
    ).also { callHolder.hold(it) }

    fun createIfNotExistAndHold(event: DialEvent) = takeIf { callHolder.exist(event.uniqueId).not() }
        ?.let {
            VrsCall(
                direction = CallDirection.OUTBOUND,
                asteriskId = event.uniqueId,
                callerId = event.callerIdNum,
                destinationId = event.dialString.split("@").firstOrNull() ?: "",
                createdAt = clock.instant(),
                vrsId = idGenerator.nextId(),
                callEndCallback = this::onCallFinish
            )
        }
        ?.also { callHolder.hold(it) }

    fun createAndHold(linkedId: String, vrsId: Long) = callHolder
        .extractVariable(vrsId)
        ?.let {
            VrsCall(
                direction = CallDirection.OUTBOUND,
                asteriskId = linkedId,
                callerId = it.callerId,
                destinationId = it.destinationId,
                createdAt = clock.instant(),
                vrsId = it.vrsCallId,
                callEndCallback = this::onCallFinish
            )
        }
        ?.also { callHolder.hold(it) }

    fun createVariable(callerId: String, destinationId: String): CallStartVariable = CallStartVariable(
        callerId = callerId,
        destinationId = destinationId,
        vrsCallId = idGenerator.nextId()
    ).also { callHolder.hold(it) }

    private fun onCallFinish(vrsCall: VrsCall) {
        callHolder.remove(vrsCall)
        vrsCall.getSummary()
            ?.takeIf { Duration.between(it.startedAt, it.finishedAt) > MIN_CALL_DURATION }
            ?.also { callHistoryDao.save(it) }
    }
}