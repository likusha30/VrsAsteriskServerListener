package org.vrs.telephone.listener.call

enum class CallDirection {
    OUTBOUND,
    INBOUND,
    UNKNOWN;

    companion object {
        fun of(name: String): CallDirection = values()
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: UNKNOWN
    }
}