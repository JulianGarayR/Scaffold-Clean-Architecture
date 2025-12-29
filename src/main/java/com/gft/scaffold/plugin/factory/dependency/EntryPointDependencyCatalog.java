package com.gft.scaffold.plugin.factory.dependency;

import com.gft.scaffold.plugin.factory.entrypoint.EntryPointTypeEnum;
import com.gft.scaffold.plugin.factory.model.PomDependency;

import java.util.List;
import java.util.Map;

public final class EntryPointDependencyCatalog {

    private static final Map<EntryPointTypeEnum, DependencySet> CATALOG = Map.of(
            EntryPointTypeEnum.KAFKA,
            new DependencySet(
                    List.of(
                            PomDependency.builder()
                                    .groupId("org.springframework.kafka")
                                    .artifactId("spring-kafka")
                                    .build(),
                            PomDependency.builder()
                                    .groupId("io.projectreactor.kafka")
                                    .artifactId("reactor-kafka")
                                    .build()
                    ),
                    List.of() // sin BOMs
            )
    );

    private EntryPointDependencyCatalog() {
    }

    public static DependencySet forType(EntryPointTypeEnum type) {
        return CATALOG.getOrDefault(type, DependencySet.empty());
    }
}
