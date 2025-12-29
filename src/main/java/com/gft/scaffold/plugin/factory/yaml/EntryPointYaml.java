package com.gft.scaffold.plugin.factory.yaml;

import com.gft.scaffold.plugin.factory.entrypoint.EntryPointTypeEnum;
import com.gft.scaffold.plugin.factory.model.YamlDefault;

import java.util.Collections;
import java.util.List;

import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EntryPointYaml {

    public static List<YamlDefault> forType(EntryPointTypeEnum type) {

        if (type == EntryPointTypeEnum.REST) {
            return List.of(
                    new YamlDefault(
                            "server:\n" +
                                    "  port: 8080\n" +
                                    "spring:\n" +
                                    "  web:\n" +
                                    "    resources:\n" +
                                    "      add-mappings: false\n",
                            (String content) -> content.contains("server:\n  port:")
                    ),
                    new YamlDefault(
                            "cors:\n" +
                                    "  allowed-origins: \"http://localhost:4200,http://localhost:8080\"\n",
                            (String content) -> content.contains("cors:\n  allowed-origins")
                    )
                );
        }

        if (type == EntryPointTypeEnum.KAFKA) {
            return List.of(
                    new YamlDefault(
                            "spring:\n" +
                                    "  kafka:\n" +
                                    "    bootstrap-servers: localhost:9092\n" +
                                    "    consumer:\n" +
                                    "      group-id: example-group\n",
                            (String content) -> content.contains("spring:\n  kafka:")
                    ),
                    new YamlDefault(
                            "adapters:\n" +
                                    "  kafka:\n" +
                                    "    consumer:\n" +
                                    "      topic: \"demo-topic\"\n",
                            (String content) -> content.contains("adapters:\n  kafka:")
                    )
            );
        }

        return Collections.emptyList();
    }
}
