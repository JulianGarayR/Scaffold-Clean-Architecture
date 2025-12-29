package com.gft.scaffold.plugin.factory.entrypoint;

import lombok.Getter;

import java.util.Locale;

@Getter
public enum EntryPointTypeEnum {
    REST("templates/entry-point/controller/definition.json"),
    KAFKA("templates/entry-point/kafka/definition.json");

    private final String templatePath;

    EntryPointTypeEnum(String templatePath) {
        this.templatePath = templatePath;
    }

    public static EntryPointTypeEnum from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Entry point type is required");
        }
        try {
            return EntryPointTypeEnum.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported entry point: " + value, ex);
        }
    }
}
