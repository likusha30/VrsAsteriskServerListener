package org.vrs.telephone.listener.pipeline.steps

import org.asteriskjava.manager.event.ManagerEvent
import org.vrs.telephone.listener.pipeline.AmiPipelineStep

interface AmiPipelineSubStep<T : ManagerEvent> : AmiPipelineStep<T> {
    fun canStart(event: T): Boolean
}