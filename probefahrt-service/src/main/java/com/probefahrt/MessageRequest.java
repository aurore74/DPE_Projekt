package com.probefahrt;

import java.util.HashMap;
import java.util.Map;

/**
 * Verantwortlich: <Name Nachname>
 *
 * Kleine DTO-Klasse für /engine-rest/message.
 * Wird genutzt für Message-Start und Message-Correlation.
 */
public class MessageRequest {

    public String messageName;
    public String businessKey;
    public Map<String, Variable> processVariables;

    public MessageRequest() {
        // Default constructor für JSON-Mapper
    }

    public MessageRequest(String messageName, String businessKey) {
        this.messageName = messageName;
        this.businessKey = businessKey;
    }

    public MessageRequest(String messageName,
                          String businessKey,
                          Boolean fahrzeugVerfuegbar,
                          Boolean alternativeGefunden) {

        this(messageName, businessKey);

        this.processVariables = new HashMap<>();

        if (fahrzeugVerfuegbar != null) {
            processVariables.put("fahrzeugVerfuegbar", new Variable(fahrzeugVerfuegbar, "Boolean"));
        }

        if (alternativeGefunden != null) {
            processVariables.put("alternativeGefunden", new Variable(alternativeGefunden, "Boolean"));
        }
    }

    public static class Variable {
        public Object value;
        public String type;

        public Variable() {}

        public Variable(Object value, String type) {
            this.value = value;
            this.type = type;
        }
    }
}
