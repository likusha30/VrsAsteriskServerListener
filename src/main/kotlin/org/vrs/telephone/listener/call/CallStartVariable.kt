package org.vrs.telephone.listener.call

data class CallStartVariable(
    val vrsCallId: Long,
    val callerId : String,
    val destinationId : String
)
