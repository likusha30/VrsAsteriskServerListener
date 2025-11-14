package org.vrs.telephone.listener

enum class Constants(val strValue: String = "", val numberValue: Int = 0) {
    EXTENSION_PREFIX(strValue = "DLPN_DialPlan"),
    CHANNEL_PREFIX(strValue = "PJSIP"),
    TRUNK_CHANNEL_PREFIX(strValue = "PJSIP/trunk"),
    CALL_IN_TRUNK_PREFIX(strValue = "callin_trunk"),
    EXTENSION_MAX_LENGTH(numberValue = 4),
    CALL_VARIABLE_NAME(strValue = "vrsCallVariable")
}