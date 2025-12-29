package com.gft.scaffold.plugin.factory.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import com.github.mustachejava.resolver.ClasspathResolver;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class TemplateRenderer {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MustacheFactory mustacheFactory = new DefaultMustacheFactory(new ClasspathResolver(""));

    public TemplateDefinition loadDefinition(String resourcePath) throws IOException {
        try (Reader reader = resourceAsReader(resourcePath)) {
            return objectMapper.readValue(reader, TemplateDefinition.class);
        }
    }

    public void render(String resource, Map<String, Object> params, Path destination) throws IOException {
        try (Reader templateReader = resourceAsReader(resource)) {
            Mustache mustache = mustacheFactory.compile(templateReader, resource);
            StringWriter buffer = new StringWriter();
            mustache.execute(buffer, params);
            buffer.flush();
            Files.createDirectories(destination.getParent());
            Files.writeString(destination, buffer.toString(), StandardCharsets.UTF_8);
        }
    }

    public void applyDefinition(TemplateDefinition definition,
                                Map<String, Object> params,
                                Path basePath,
                                Consumer<Path> onSkip) throws IOException {
        for (String folder : definition.getFolders()) {
            Files.createDirectories(resolvePath(basePath, folder, params));
        }
        for (Map.Entry<String, String> entry : definition.getFiles().entrySet()) {
            Path destination = resolvePath(basePath, entry.getValue(), params);
            if (Files.exists(destination)) {
                if (onSkip != null) {
                    onSkip.accept(destination);
                }
                continue;
            }
            render(entry.getKey(), params, destination);
        }
    }

    private Path resolvePath(Path basePath, String template, Map<String, Object> params) {
        return basePath.resolve(resolvePlaceholders(template, params));
    }

    public String resolvePlaceholders(String template, Map<String, Object> params) {
        String resolved = template;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            resolved = resolved.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        }
        return resolved;
    }

    private Reader resourceAsReader(String path) throws IOException {
        ClassLoader classLoader = getClass().getClassLoader();
        InputStream stream = classLoader.getResourceAsStream(path);
        if (stream == null && !path.startsWith("templates/")) {
            stream = classLoader.getResourceAsStream("templates/" + path);
        }
        if (stream == null && path.startsWith("templates/")) {
            stream = classLoader.getResourceAsStream(path.substring("templates/".length()));
        }
        if (stream == null) {
            throw new IOException("Resource not found: " + path);
        }
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }

    public Map<String, Object> defaultParams(String projectName, String basePackage) {
        Map<String, Object> params = new HashMap<>();
        params.put("projectName", projectName);
        params.put("projectNameLower", projectName.toLowerCase());
        params.put("package", basePackage);
        params.put("packagePath", basePackage.replace('.', '/'));
        params.put("packageName", basePackage);
        return params;
    }
}
