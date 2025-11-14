package org.vrs.telephone.listener.events

const val TRUNK_START_PREFIX = "PJSIP/trunk"
val EXTERNAL_OUTGOING_PATTERN = "PJSIP/[0-9]{3}-.*".toRegex()
const val EXTERNAL_CALLER_ID_LENGTH = 12