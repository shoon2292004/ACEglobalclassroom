package com.globalclassroom.config;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.globalclassroom.dto.InstantIsoSerializer;

import java.time.Instant;

/**
 * Creates the Spring MVC Jackson {@link ObjectMapper} with {@link Instant} ISO-8601 serialization
 * without requiring external dependencies beyond {@code jackson-databind}.
 */
public final class JacksonObjectMapperFactory {

    private JacksonObjectMapperFactory() {
    }

    public static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        boolean jsr310Registered = false;
        try {
            Class<?> javaTimeModuleClass = Class.forName("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule");
            if (Module.class.isAssignableFrom(javaTimeModuleClass)) {
                Module module = (Module) javaTimeModuleClass.getDeclaredConstructor().newInstance();
                mapper.registerModule(module);
                jsr310Registered = true;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // jackson-datatype-jsr310 is not on the classpath; fallback serializer handles Instant below.
        }

        if (!jsr310Registered) {
            SimpleModule instantModule = new SimpleModule("GlobalClassroomInstantModule");
            instantModule.addSerializer(Instant.class, new InstantIsoSerializer());
            mapper.registerModule(instantModule);
        }

        return mapper;
    }
}
