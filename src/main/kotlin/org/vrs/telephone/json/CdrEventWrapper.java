package org.vrs.telephone.json;

import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.asteriskjava.manager.event.CdrEvent;

public class CdrEventWrapper extends CdrEvent {
    @JsonCreator
    public CdrEventWrapper() {
        super(new HashMap<>());
    }
}
