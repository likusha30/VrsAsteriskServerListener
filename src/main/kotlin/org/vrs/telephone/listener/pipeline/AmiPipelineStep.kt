package org.vrs.telephone.listener.pipeline

import org.asteriskjava.manager.event.ManagerEvent

interface AmiPipelineStep<T : ManagerEvent> {
    fun map(context: PipelineContext<T>)
}