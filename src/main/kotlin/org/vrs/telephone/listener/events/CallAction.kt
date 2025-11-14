package org.vrs.telephone.listener.events

import java.time.Instant

interface CallAction {
    fun status(): CallActionStatus
    fun eventTime(): Instant
}