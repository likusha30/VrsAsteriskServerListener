package org.vrs.telephone.json;

import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.asteriskjava.manager.event.NewStateEvent;

public class NewStateEventWrapper extends NewStateEvent {
    @JsonCreator
    public NewStateEventWrapper() {
        super(new HashMap<>());
    }
}
