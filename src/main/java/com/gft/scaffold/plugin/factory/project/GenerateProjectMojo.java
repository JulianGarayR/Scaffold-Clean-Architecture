package com.gft.scaffold.plugin.factory.project;

import com.gft.scaffold.plugin.factory.common.TemplateDefinition;
import com.gft.scaffold.plugin.factory.common.TemplateRenderer;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mojo(name = "generate", defaultPhase = LifecyclePhase.NONE, requiresProject = false)
public class GenerateProjectMojo extends AbstractMojo {

    private static final String DEFAULT_PLUGIN_VERSION = "1.0-SNAPSHOT";
    private static final Set<String> SUPPORTED_JAVA_VERSIONS = Set.of("11", "17", "21");

    @Parameter(property = "name", required = true)
    private String projectName;

    @Parameter(property = "package", required = true)
    private String basePackage;

    @Parameter(property = "type", defaultValue = "imperative")
    private String architectureType;

    @Parameter(property = "outputDirectory", defaultValue = "${session.executionRootDirectory}")
    private String outputDirectory;

    @Parameter(property = "javaVersion", defaultValue = "21")
    private String javaVersion;

    private final TemplateRenderer renderer = new TemplateRenderer();

    @Override
    public void execute() throws MojoExecutionException {
        validateInputs();
        Path basePath = Path.of(outputDirectory).resolve(projectName);
        try {
            Files.createDirectories(basePath);
            createProjectStructure(basePath);
            applyProjectTemplates(basePath);
            getLog().info("Project generated at: " + basePath.toAbsolutePath());
        } catch (IOException e) {
            throw new MojoExecutionException("Error generating the project", e);
        }
    }

    private void validateInputs() throws MojoExecutionException {
        if (!architectureType.equalsIgnoreCase("imperative")) {
            throw new MojoExecutionException("Only type=imperative is currently supported");
        }
        if (projectName.trim().isEmpty()) {
            throw new MojoExecutionException("Project name cannot be empty");
        }
        if (!basePackage.matches("[a-zA-Z_][a-zA-Z0-9_.]*")) {
            throw new MojoExecutionException("Base package is not valid: " + basePackage);
        }
        if (!isSupportedJavaVersion(javaVersion)) {
            throw new MojoExecutionException("Unsupported Java version: " + javaVersion + ". Use 11, 17, or 21.");
        }
        if (outputDirectory == null || outputDirectory.isBlank()) {
            outputDirectory = System.getProperty("user.dir");
        }
    }

    private boolean isSupportedJavaVersion(String version) {
        return SUPPORTED_JAVA_VERSIONS.contains(version);
    }

    private void createProjectStructure(Path basePath) throws IOException {
        // Base folders aligned with clean architecture layers.
        List<String> folders = List.of(
                "application",
                "domain/model",
                "domain/usecase",
                "infrastructure/entrypoint",
                "infrastructure/adapter"
        );

        Path mainJava = basePath.resolve("src/main/java");
        Path testJava = basePath.resolve("src/test/java");
        Files.createDirectories(mainJava);
        Files.createDirectories(testJava);

        Path packagePath = mainJava.resolve(basePackage.replace('.', '/'));
        Files.createDirectories(packagePath);

        for (String folder : folders) {
            Files.createDirectories(packagePath.resolve(folder));
        }
    }

    private void applyProjectTemplates(Path basePath) throws IOException, MojoExecutionException {
        TemplateDefinition definition = renderer.loadDefinition("templates/project/definition.json");
        Map<String, Object> params = buildTemplateParams();
        for (String folder : definition.getFolders()) {
            Files.createDirectories(basePath.resolve(resolve(folder, params)));
        }
        for (Map.Entry<String, String> fileEntry : definition.getFiles().entrySet()) {
            Path destination = basePath.resolve(resolve(fileEntry.getValue(), params));
            renderer.render(fileEntry.getKey(), params, destination);
        }
    }

    private Map<String, Object> buildTemplateParams() {
        Map<String, Object> params = renderer.defaultParams(projectName, basePackage);
        params.put("javaVersion", javaVersion);
        params.put("architectureType", architectureType);
        params.put("pluginVersion", resolvePluginVersion());
        params.put("baseApplicationPackage", basePackage + ".application");
        params.put("baseApplicationPackagePath", (basePackage + ".application").replace('.', '/'));
        params.put("mainClassName", "MainApplication");
        return params;
    }

    private String resolve(String template, Map<String, Object> params) {
        String resolved = template;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            resolved = resolved.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        }
        return resolved;
    }


    private String resolvePluginVersion() {
        Package pkg = getClass().getPackage();
        if (pkg != null) {
            String implementationVersion = pkg.getImplementationVersion();
            if (implementationVersion != null && !implementationVersion.isBlank()) {
                return implementationVersion;
            }
        }
        return DEFAULT_PLUGIN_VERSION;
    }

    void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    void setArchitectureType(String architectureType) {
        this.architectureType = architectureType;
    }

    void setOutputDirectory(String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }

    void setJavaVersion(String javaVersion) {
        this.javaVersion = javaVersion;
    }
}
