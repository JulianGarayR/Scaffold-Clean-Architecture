package com.gft.scaffold.plugin.factory.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PomDependency {

    private String groupId;
    private String artifactId;
    private String version;
    private String scope;
    private String type;
    private boolean bom;

    public static PomDependency bom(String groupId, String artifactId, String version, String type, String scope) {
        return PomDependency.builder()
                .groupId(groupId)
                .artifactId(artifactId)
                .version(version)
                .type(type)
                .scope(scope)
                .bom(true)
                .build();
    }
}
