package com.gft.scaffold.plugin.factory.dependency;

import com.gft.scaffold.plugin.factory.adapter.AdapterTypeEnum;
import com.gft.scaffold.plugin.factory.model.PomDependency;

import java.util.List;
import java.util.Map;

public final class DrivenAdapterDependencyCatalog {

    private static final Map<AdapterTypeEnum, DependencySet> CATALOG =
            Map.of(
                    AdapterTypeEnum.MONGODB,
                    new DependencySet(
                            List.of(
                                    PomDependency.builder()
                                            .groupId("org.springframework.boot")
                                            .artifactId("spring-boot-starter-data-mongodb")
                                            .build()
                            ),
                            List.of()
                    ),

                    AdapterTypeEnum.S3,
                    new DependencySet(
                            List.of(
                                    PomDependency.builder()
                                            .groupId("software.amazon.awssdk")
                                            .artifactId("s3")
                                            .build()
                            ),
                            List.of(
                                    PomDependency.bom(
                                            "software.amazon.awssdk",
                                            "bom",
                                            "2.40.15",
                                            "pom",
                                            "import"
                                    )
                            )
                    )
            );

    private DrivenAdapterDependencyCatalog() {
    }

    public static DependencySet forAdapter(AdapterTypeEnum type) {
        return CATALOG.getOrDefault(type, DependencySet.empty());
    }
}
