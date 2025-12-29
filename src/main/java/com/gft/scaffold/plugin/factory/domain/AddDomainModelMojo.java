package com.gft.scaffold.plugin.factory.domain;

import com.gft.scaffold.plugin.factory.common.ProjectPathResolver;
import com.gft.scaffold.plugin.factory.common.InputValidator;
import com.gft.scaffold.plugin.factory.common.TemplateDefinition;
import com.gft.scaffold.plugin.factory.common.TemplateRenderer;
import com.gft.scaffold.plugin.factory.common.TemplateUtils;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Mojo(name = "add-domain-model", defaultPhase = LifecyclePhase.NONE, requiresProject = false)
public class AddDomainModelMojo extends AbstractMojo {

    private static final String TEMPLATE_DEFINITION = "templates/domain-model/definition.json";

    @Parameter(property = "name", required = true)
    private String projectName;

    @Parameter(property = "package", required = true)
    private String basePackage;

    @Parameter(property = "outputDirectory", defaultValue = "${session.executionRootDirectory}")
    private String outputDirectory;

    @Parameter(property = "modelName", required = true)
    private String modelName;

    private final TemplateRenderer renderer = new TemplateRenderer();
    private String normalizedModelName;
    private String modelDirectorySegment;

    @Override
    public void execute() throws MojoExecutionException {
        outputDirectory = InputValidator.validateCommon(projectName, basePackage, outputDirectory);
        normalizedModelName = normalizeModelName();
        modelDirectorySegment = normalizedModelName.toLowerCase(Locale.ROOT);
        Path projectPath = ProjectPathResolver.resolveProjectPath(outputDirectory, projectName);
        TemplateDefinition definition = TemplateUtils.loadDefinition(renderer, TEMPLATE_DEFINITION, "domain model");
        Map<String, Object> params = buildParams();
        params.put("enhancedDomain", Boolean.TRUE.equals(params.get("enhancedDomain")));
        TemplateUtils.applyDefinition(renderer, definition, params, projectPath, "Error generating the domain model", path ->
                getLog().warn(path + " already exists. Skipping generation."));
        getLog().info("Domain model " + normalizedModelName + " generated at: " + projectPath.toAbsolutePath());
    }

    private Map<String, Object> buildParams() {
        Map<String, Object> params = new HashMap<>(renderer.defaultParams(projectName, basePackage));
        String modelPackage = basePackage + ".domain.model." + modelDirectorySegment;
        String gatewayPackage = modelPackage + ".gateways";
        params.put("modelClassName", normalizedModelName);
        params.put("modelPackage", modelPackage);
        params.put("modelPackagePath", modelPackage.replace('.', '/'));
        params.put("gatewayPackage", gatewayPackage);
        params.put("gatewayPackagePath", gatewayPackage.replace('.', '/'));
        params.put("modelDirectorySegment", modelDirectorySegment);
        return params;
    }

    private String normalizeModelName() throws MojoExecutionException {
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new MojoExecutionException("Model name cannot be empty");
        }
        String trimmed = modelName.trim();
        if (!trimmed.matches("[A-Za-z][A-Za-z0-9]*")) {
            throw new MojoExecutionException("Model name must be alphanumeric and start with a letter: " + trimmed);
        }
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }
}
