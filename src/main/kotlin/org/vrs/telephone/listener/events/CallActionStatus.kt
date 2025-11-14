package org.vrs.telephone.listener.events

enum class CallActionStatus(val order: Int) {
    ANSWERED(100),
    FINISHED(200),
    UNKNOWN(1000);

    companion object {
        fun of(name: String): CallActionStatus = values()
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: UNKNOWN
    }
}