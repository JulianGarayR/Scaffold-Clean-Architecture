package com.gft.scaffold.plugin.factory.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.maven.plugin.MojoExecutionException;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Helper utilities to load and apply template definitions with consistent error handling.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TemplateUtils {

    public static TemplateDefinition loadDefinition(TemplateRenderer renderer, String templatePath, String context)
            throws MojoExecutionException {
        try {
            return renderer.loadDefinition(templatePath);
        } catch (Exception e) {
            throw new MojoExecutionException("Could not load template for " + context, e);
        }
    }

    public static void applyDefinition(TemplateRenderer renderer,
                                       TemplateDefinition definition,
                                       Map<String, Object> params,
                                       Path projectPath,
                                       String errorMessage,
                                       Consumer<Path> onSkip) throws MojoExecutionException {
        try {
            renderer.applyDefinition(definition, params, projectPath, onSkip);
        } catch (Exception e) {
            throw new MojoExecutionException(errorMessage, e);
        }
    }
}

