package com.gft.scaffold.plugin.factory.common;

import com.gft.scaffold.plugin.factory.model.YamlDefault;
import org.apache.maven.plugin.MojoExecutionException;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import lombok.NoArgsConstructor;
import lombok.AccessLevel;

/** Utility class that merges YAML snippets into existing configuration files. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class YamlUpdater {

    private static final DumperOptions OPTIONS = new DumperOptions();
    private static final Yaml PARSER;
    private static final Yaml DUMPER;

    static {
        OPTIONS.setPrettyFlow(true);
        OPTIONS.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        OPTIONS.setLineBreak(DumperOptions.LineBreak.UNIX);
        PARSER = new Yaml();
        DUMPER = new Yaml(OPTIONS);
    }

    public static void merge(Path yamlFile, String snippet, Predicate<String> marker) throws IOException {
        if (snippet == null || snippet.isBlank()) {
            return;
        }
        Path parent = yamlFile.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(yamlFile)) {
            Files.writeString(yamlFile, snippet, StandardCharsets.UTF_8);
            return;
        }
        String existing = Files.readString(yamlFile, StandardCharsets.UTF_8);
        if (marker != null && marker.test(existing)) {
            return;
        }
        String merged = mergeYaml(existing, snippet);
        Files.writeString(yamlFile, merged, StandardCharsets.UTF_8);
    }

    private static String mergeYaml(String existingYaml, String snippetYaml) throws IOException {
        Object existing = parseYaml(existingYaml);
        Object snippet = parseYaml(snippetYaml);
        Object merged = mergeYamlNodes(existing, snippet);
        return DUMPER.dump(merged == null ? new LinkedHashMap<>() : merged);
    }

    private static Object parseYaml(String yamlContent) throws IOException {
        if (yamlContent == null || yamlContent.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            Object loaded = PARSER.load(yamlContent);
            return loaded == null ? new LinkedHashMap<>() : loaded;
        } catch (YAMLException e) {
            throw new IOException("Invalid YAML content", e);
        }
    }

    private static Object mergeYamlNodes(Object target, Object addition) {
        if (target == null) {
            return addition;
        }
        if (addition == null) {
            return target;
        }
        if (target instanceof Map && addition instanceof Map) {
            Map<?, ?> targetMap = (Map<?, ?>) target;
            Map<?, ?> additionMap = (Map<?, ?>) addition;
            Map<Object, Object> merged = new LinkedHashMap<Object, Object>();
            merged.putAll((Map) targetMap);
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) additionMap).entrySet()) {
                final Object key = entry.getKey();
                final Object value = entry.getValue();
                merged.merge(key, value, YamlUpdater::mergeYamlNodes);
            }
            return merged;
        }
        if (target instanceof List && addition instanceof List) {
            List<?> targetList = (List<?>) target;
            List<?> additionList = (List<?>) addition;
            List<Object> merged = new ArrayList<Object>(targetList);
            for (Object entry : additionList) {
                if (!merged.contains(entry)) {
                    merged.add(entry);
                }
            }
            return merged;
        }
        return target;
    }

    public static void applyYamlDefaults(Path projectPath, List<YamlDefault> defaultsList, String context) throws MojoExecutionException {
        if (defaultsList == null || defaultsList.isEmpty()) {
            return;
        }
        Path resourcesDir = projectPath.resolve("src/main/resources");
        Path yamlFile = resourcesDir.resolve("application.yml");
        try {
            for (YamlDefault defaults : defaultsList) {
                String snippet = defaults.getSnippet();
                if (snippet == null || snippet.isBlank()) {
                    continue;
                }
                YamlUpdater.merge(yamlFile, snippet, defaults.getMarker());
            }
        } catch (IOException e) {
            throw new MojoExecutionException("Could not update application.yml with " + context + " defaults", e);
        }
    }
}
