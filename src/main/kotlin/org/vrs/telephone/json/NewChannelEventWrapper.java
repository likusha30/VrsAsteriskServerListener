package org.vrs.telephone.json;

import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.asteriskjava.manager.event.NewChannelEvent;

@JsonDeserialize
public class NewChannelEventWrapper extends NewChannelEvent {
    @JsonCreator
    public NewChannelEventWrapper() {
        super(new HashMap<>());
    }
}
