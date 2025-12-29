package com.gft.scaffold.plugin.factory.entrypoint;

import com.gft.scaffold.plugin.factory.common.*;
import com.gft.scaffold.plugin.factory.dependency.DependencySet;
import com.gft.scaffold.plugin.factory.dependency.EntryPointDependencyCatalog;
import com.gft.scaffold.plugin.factory.yaml.EntryPointYaml;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Mojo(name = "add-entry-point", defaultPhase = LifecyclePhase.NONE, requiresProject = false)
public class AddEntryPointMojo extends AbstractMojo {

    private EntryPointTypeEnum entryPointTypeEnum;

    @Parameter(property = "name")
    private String projectName;

    @Parameter(property = "package")
    private String basePackage;

    @Parameter(property = "outputDirectory", defaultValue = "${session.executionRootDirectory}")
    private String outputDirectory;

    @Parameter(property = "entryPointType", required = true)
    private String entryPointType;

    @Parameter(property = "entryPointName", required = true)
    private String entryPointName;

    private final TemplateRenderer renderer = new TemplateRenderer();

    @Override
    public void execute() throws MojoExecutionException {

        outputDirectory = InputValidator.validateEntryPointInputs(
                projectName, basePackage, outputDirectory, entryPointType, entryPointName);

        entryPointTypeEnum = EntryPointTypeEnum.from(entryPointType);

        Path projectPath = ProjectPathResolver.resolveProjectPath(outputDirectory, projectName);

        TemplateDefinition definition = TemplateUtils.loadDefinition(
                renderer,
                entryPointTypeEnum.getTemplatePath(),
                "entry point " + entryPointTypeEnum
        );

        Map<String, Object> params = buildParams(entryPointTypeEnum);

        TemplateUtils.applyDefinition(
                renderer,
                definition,
                params,
                projectPath,
                "Error generating the entry point",
                path -> getLog().warn(path + " already exists. Skipping generation.")
        );

        applyDependencies(projectPath);
        ensureYamlDefaults(projectPath);

        getLog().info("Entry point " + entryPointTypeEnum.name().toLowerCase()
                + " generated at: " + projectPath.toAbsolutePath());
    }

    private void applyDependencies(Path projectPath) throws MojoExecutionException {
        DependencySet set = EntryPointDependencyCatalog.forType(entryPointTypeEnum);
        try {
            PomUpdater.ensureFromCatalog(projectPath, set);
        } catch (IOException e) {
            throw new MojoExecutionException("Error updating pom.xml", e);
        }
    }

    private void ensureYamlDefaults(Path projectPath) throws MojoExecutionException {
        var defaultsList = EntryPointYaml.forType(entryPointTypeEnum);
        YamlUpdater.applyYamlDefaults(projectPath, defaultsList, entryPointTypeEnum.name());
    }

    private Map<String, Object> buildParams(EntryPointTypeEnum type) {
        String resolvedName = entryPointName.trim();
        Map<String, Object> params = new HashMap<>(renderer.defaultParams(projectName, basePackage));

        params.put("entryPointName", resolvedName);
        params.put("controllerPath", toKebabCase(resolvedName));
        params.put("entryPointPackage", basePackage + ".infrastructure.entrypoint");
        params.put("restEntryPointPath", "controller");
        params.put("kafkaEntryPointPath", "kafka");
        params.put("type", type.name().toLowerCase());

        return params;
    }

    private String toKebabCase(String value) {
        StringBuilder builder = new StringBuilder();
        char[] chars = value.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (Character.isUpperCase(c) && i > 0) {
                builder.append('-');
            }
            builder.append(Character.toLowerCase(c));
        }
        return builder.toString();
    }
}
