package com.gft.scaffold.plugin.factory.usecase;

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
import java.util.Map;

@Mojo(name = "add-use-case", defaultPhase = LifecyclePhase.NONE, requiresProject = false)
public class AddUseCaseMojo extends AbstractMojo {

    private static final String TEMPLATE_DEFINITION = "templates/use-case/definition.json";

    @Parameter(property = "name", required = true)
    private String projectName;

    @Parameter(property = "package", required = true)
    private String basePackage;

    @Parameter(property = "outputDirectory", defaultValue = "${session.executionRootDirectory}")
    private String outputDirectory;

    @Parameter(property = "useCaseName", required = true)
    private String useCaseName;

    private final TemplateRenderer renderer = new TemplateRenderer();
    private String normalizedUseCaseName;
    private String useCaseDirectorySegment;

    @Override
    public void execute() throws MojoExecutionException {
        outputDirectory = InputValidator.validateCommon(projectName, basePackage, outputDirectory);
        normalizedUseCaseName = normalizeUseCaseName();
        useCaseDirectorySegment = normalizedUseCaseName.toLowerCase();
        Path projectPath = ProjectPathResolver.resolveProjectPath(outputDirectory, projectName);
        TemplateDefinition definition = TemplateUtils.loadDefinition(renderer, TEMPLATE_DEFINITION, "use case");
        Map<String, Object> params = buildParams();
        TemplateUtils.applyDefinition(renderer, definition, params, projectPath, "Error generating the use case", path ->
                getLog().warn(path + " already exists. Skipping generation."));
        getLog().info("Use case " + normalizedUseCaseName + " generated at: " + projectPath.toAbsolutePath());
    }

    private Map<String, Object> buildParams() {
        Map<String, Object> params = new HashMap<>(renderer.defaultParams(projectName, basePackage));
        String useCaseClassName = normalizedUseCaseName;
        String packageName = basePackage + ".domain.usecase";
        params.put("useCaseClassName", useCaseClassName);
        params.put("useCasePackage", packageName);
        params.put("useCasePackagePath", packageName.replace('.', '/'));
        params.put("useCaseDirectorySegment", useCaseDirectorySegment);
        params.put("useCaseDirectoryPath", (packageName + "." + useCaseDirectorySegment).replace('.', '/'));
        return params;
    }

    private String normalizeUseCaseName() throws MojoExecutionException {
        if (useCaseName == null || useCaseName.trim().isEmpty()) {
            throw new MojoExecutionException("Use case name cannot be empty");
        }
        String trimmed = useCaseName.trim();
        if (trimmed.length() > 7 && trimmed.toLowerCase().endsWith("usecase")) {
            trimmed = trimmed.substring(0, trimmed.length() - 7);
        }
        if (trimmed.isEmpty()) {
            throw new MojoExecutionException("Use case name cannot be empty");
        }
        if (!trimmed.matches("[A-Za-z][A-Za-z0-9]*")) {
            throw new MojoExecutionException("Use case name must be alphanumeric and start with a letter: " + trimmed);
        }
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }
}
