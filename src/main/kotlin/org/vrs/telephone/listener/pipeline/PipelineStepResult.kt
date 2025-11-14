package org.vrs.telephone.listener.pipeline

import org.asteriskjava.manager.event.ManagerEvent

enum class PipelineStepState {
    EXECUTE,
    SKIP,
    FAIL
}

enum class PipelineContextValues {
    CALL_INSTANCE
}

data class PipelineContext<T : ManagerEvent>(
    val event: T,
    val values: MutableMap<PipelineContextValues, Any> = mutableMapOf()
)
