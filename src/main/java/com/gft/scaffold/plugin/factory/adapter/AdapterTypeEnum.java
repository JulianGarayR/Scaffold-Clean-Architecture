package com.gft.scaffold.plugin.factory.adapter;

import lombok.Getter;

import java.util.Locale;

@Getter
public enum AdapterTypeEnum {
    MONGODB("templates/driven-adapter/mongodb/definition.json"),
    S3("templates/driven-adapter/s3/definition.json");

    private final String templatePath;

    AdapterTypeEnum(String templatePath) {
        this.templatePath = templatePath;
    }

    public static AdapterTypeEnum from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Adapter type is required");
        }
        try {
            return AdapterTypeEnum.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported adapter type: " + value, ex);
        }
    }
}
