package org.vrs.telephone.json

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import org.asteriskjava.manager.event.CdrEvent
import org.asteriskjava.manager.event.DialEvent
import org.asteriskjava.manager.event.ManagerEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.manager.event.NewStateEvent
import java.time.Instant

data class EchoEvent(
    val timestamp: Instant,
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", include = JsonTypeInfo.As.PROPERTY, visible = true)
    @JsonSubTypes(
        JsonSubTypes.Type(value = CdrEvent::class, name = "CdrEvent"),
        JsonSubTypes.Type(value = CdrEventWrapper::class, name = "CdrEventWrapper"),
        JsonSubTypes.Type(value = NewStateEvent::class, name = "NewStateEvent"),
        JsonSubTypes.Type(value = NewStateEventWrapper::class, name = "NewStateEventWrapper"),
        JsonSubTypes.Type(value = DialEvent::class, name = "DialEvent"),
        JsonSubTypes.Type(value = DialEventWrapper::class, name = "DialEventWrapper"),
        JsonSubTypes.Type(value = NewChannelEvent::class, name = "NewChannelEvent"),
        JsonSubTypes.Type(value = NewChannelEventWrapper::class, name = "NewChannelEventWrapper"),
    )
    @JsonIgnoreProperties(value = ["source"])
    val payload: ManagerEvent
)
