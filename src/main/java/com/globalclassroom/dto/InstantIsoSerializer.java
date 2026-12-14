package com.globalclassroom.dto;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.time.Instant;

/**
 * Serializes {@link Instant} values as ISO-8601 strings without requiring jackson-datatype-jsr310.
 */
public class InstantIsoSerializer extends StdSerializer<Instant> {

    private static final long serialVersionUID = 1L;

    public InstantIsoSerializer() {
        super(Instant.class);
    }

    @Override
    public void serialize(Instant value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (value == null) {
            gen.writeNull();
        } else {
            gen.writeString(value.toString());
        }
    }
}
