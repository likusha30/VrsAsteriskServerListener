package org.vrs.telephone.api.controller

import org.asteriskjava.manager.event.CdrEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.manager.event.NewStateEvent
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.vrs.telephone.json.CdrEventWrapper
import org.vrs.telephone.json.EchoEvent
import org.vrs.telephone.json.NewChannelEventWrapper
import org.vrs.telephone.json.NewStateEventWrapper
import org.vrs.telephone.listener.VrsAmiListener

@Controller
@RequestMapping("demo")
class DemoController(
    private val listener: VrsAmiListener,
) {
    @PostMapping("/play")
    fun externalCall(
        @RequestBody events: List<EchoEvent>,
    ): ResponseEntity<Void> = also { events.onEach { listener.dispatch(it) } }.let { ResponseEntity.noContent().build() }

    private fun VrsAmiListener.dispatch(echoEvent: EchoEvent) {
        var payload = echoEvent.payload
        when (payload) {
            is CdrEventWrapper -> this.handleEvent(payload as CdrEvent)
            is NewChannelEventWrapper -> this.handleEvent(payload as NewChannelEvent)
            is NewStateEventWrapper -> this.handleEvent(payload as NewStateEvent)
        }
    }
}