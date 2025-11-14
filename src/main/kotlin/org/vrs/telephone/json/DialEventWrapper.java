package org.vrs.telephone.json;

import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.asteriskjava.manager.event.DialEvent;

public class DialEventWrapper extends DialEvent {
    @JsonCreator
    public DialEventWrapper() {
        super(new HashMap<>());
    }
}
