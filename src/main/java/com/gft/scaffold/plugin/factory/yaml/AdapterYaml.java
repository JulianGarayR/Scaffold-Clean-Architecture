package com.gft.scaffold.plugin.factory.yaml;

import com.gft.scaffold.plugin.factory.adapter.AdapterTypeEnum;
import com.gft.scaffold.plugin.factory.model.YamlDefault;

import java.util.List;

import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AdapterYaml {

    public static List<YamlDefault> forType(AdapterTypeEnum type) {
        if (type == AdapterTypeEnum.MONGODB) {
            return List.of(
                    new YamlDefault(
                            "spring:\n" +
                                    "  data:\n" +
                                    "    mongodb:\n" +
                                    "      uri: mongodb://localhost:27017/test\n",
                            (String content) -> content.contains("spring:\n  data:\n    mongodb:")
                    )
            );
        }

        if (type == AdapterTypeEnum.S3) {
            return List.of(
                    new YamlDefault(
                            "adapters:\n" +
                                    "  aws:\n" +
                                    "    s3:\n" +
                                    "      bucketName: test-bucket\n" +
                                    "      region: us-east-1\n" +
                                    "      accessKey: your-access-key\n" +
                                    "      secretKey: your-secret-key\n",
                            (String content) -> content.contains("adapters:\n  aws:\n    s3:")
                    )
            );
        }

        return List.of();
    }
}
