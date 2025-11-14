package org.vrs.telephone.listener.service

import org.springframework.stereotype.Service
import org.vrs.telephone.listener.call.CallStartVariable
import org.vrs.telephone.listener.call.VrsCall
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap

@Service
class ActiveCallHolder(
    private val calls: ConcurrentMap<String, VrsCall> = ConcurrentHashMap(),
    private val variables: ConcurrentMap<Long, CallStartVariable> = ConcurrentHashMap()
) {
    fun hold(call: VrsCall) = call.asteriskId.also { calls[it] = call }

    fun hold(variable: CallStartVariable) = variable.vrsCallId.also { variables[it] = variable }

    fun extract(asteriskId: String): VrsCall? = calls[asteriskId]

    fun extractVariable(vrsId: Long): CallStartVariable? = variables[vrsId]

    fun exist(asteriskId: String): Boolean = calls.containsKey(asteriskId)

    fun remove(call: VrsCall) {
        calls.remove(call.asteriskId)
        variables.remove(call.vrsId)
    }

    fun clear() = calls.clear()
}