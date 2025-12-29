package com.gft.scaffold.plugin.factory.adapter;

import com.gft.scaffold.plugin.factory.common.YamlUpdater;
import com.gft.scaffold.plugin.factory.common.InputValidator;
import com.gft.scaffold.plugin.factory.common.TemplateRenderer;
import com.gft.scaffold.plugin.factory.common.TemplateUtils;
import com.gft.scaffold.plugin.factory.common.PomUpdater;
import com.gft.scaffold.plugin.factory.common.ProjectPathResolver;
import com.gft.scaffold.plugin.factory.common.TemplateDefinition;
import com.gft.scaffold.plugin.factory.dependency.DrivenAdapterDependencyCatalog;
import com.gft.scaffold.plugin.factory.dependency.DependencySet;
import com.gft.scaffold.plugin.factory.yaml.AdapterYaml;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Mojo(name = "add-driven-adapter", defaultPhase = LifecyclePhase.NONE, requiresProject = false)
public class AddDrivenAdapterMojo extends AbstractMojo {

    @Parameter(property = "name", required = true)
    private String projectName;

    @Parameter(property = "package", required = true)
    private String basePackage;

    @Parameter(property = "outputDirectory", defaultValue = "${session.executionRootDirectory}")
    private String outputDirectory;

    @Parameter(property = "adapterType", required = true)
    private String adapterType;

    @Parameter(property = "adapterName", required = true)
    private String adapterName;

    private AdapterTypeEnum adapterTypeEnum;
    private final TemplateRenderer renderer = new TemplateRenderer();

    @Override
    public void execute() throws MojoExecutionException {

        outputDirectory = InputValidator.validateAdapterInputs(
                projectName, basePackage, outputDirectory, adapterType, adapterName
        );

        Path projectPath = ProjectPathResolver.resolveProjectPath(
                outputDirectory, projectName, true
        );

        adapterTypeEnum = AdapterTypeEnum.from(adapterType);

        Map<String, Object> params = buildParams();

        if (adapterTypeEnum == AdapterTypeEnum.MONGODB) {
            createDomainModel(projectPath, params);
        }

        TemplateDefinition definition = TemplateUtils.loadDefinition(
                renderer,
                adapterTypeEnum.getTemplatePath(),
                "adapter " + adapterTypeEnum
        );

        TemplateUtils.applyDefinition(
                renderer,
                definition,
                params,
                projectPath,
                "Error generating driven adapter",
                p -> getLog().warn(p + " already exists. Skipping generation.")
        );

        applyDependencies(projectPath);
        ensureYamlDefaults(projectPath);

        getLog().info("Driven adapter " + adapterTypeEnum +
                " generated at: " + projectPath.toAbsolutePath());
    }

    private void applyDependencies(Path projectPath) throws MojoExecutionException {
        DependencySet dependencySet = DrivenAdapterDependencyCatalog.forAdapter(adapterTypeEnum);
        try {
            PomUpdater.ensureFromCatalog(projectPath, dependencySet);
        } catch (IOException e) {
            throw new MojoExecutionException("Error updating pom.xml", e);
        }
    }

    private void ensureYamlDefaults(Path projectPath) throws MojoExecutionException {
        var defaultsList = AdapterYaml.forType(adapterTypeEnum);
        YamlUpdater.applyYamlDefaults(projectPath, defaultsList, String.valueOf(adapterTypeEnum));
    }

    private Map<String, Object> buildParams() {
        Map<String, Object> params = new HashMap<>(renderer.defaultParams(projectName, basePackage));
        String trimmedName = adapterName.trim();
        String normalizedName = Character.toUpperCase(trimmedName.charAt(0)) + trimmedName.substring(1);
        String adapterNameLower = normalizedName.toLowerCase(Locale.ROOT);
        String adapterVariableName = Character.toLowerCase(normalizedName.charAt(0)) + normalizedName.substring(1);

        params.put("adapterName", normalizedName);
        params.put("adapterNameLower", adapterNameLower);
        params.put("adapterVariableName", adapterVariableName);
        params.put("adapterVariableListName", adapterVariableName + "List");
        params.put("adapterModel", normalizedName + "Data");
        params.put("domainModel", normalizedName);
        params.put("modelClassName", normalizedName);
        params.put("modelInstanceName", adapterVariableName);
        params.put("gatewayCrud", true);
        params.put("gatewayInstanceName", adapterVariableName);
        params.put("gatewayListInstanceName", adapterVariableName + "List");
        switch (adapterTypeEnum) {
            case MONGODB:
                populateMongoParams(params, normalizedName, adapterNameLower, adapterVariableName);
                break;
            case S3:
                populateS3Params(params, normalizedName);
                break;
            default:
                throw new IllegalStateException("Unsupported adapter type " + adapterTypeEnum);
        }
        return params;
    }

    private void populateMongoParams(Map<String, Object> params,
                                     String normalizedName,
                                     String adapterNameLower,
                                     String adapterVariableName) {
        String adapterBasePackage = basePackage + ".infrastructure.adapter.mongodb";
        String adapterBasePath = adapterBasePackage.replace('.', '/');
        String adapterPackage = adapterBasePackage + ".adapter";
        String documentPackage = adapterBasePackage + ".document";
        String repositoryPackage = adapterBasePackage + ".repository";
        String domainModelPackage = basePackage + ".domain.model." + adapterNameLower;
        String domainGatewayPackage = domainModelPackage + ".gateways";
        String modelPackagePath = domainModelPackage.replace('.', '/');
        String gatewayPackagePath = domainGatewayPackage.replace('.', '/');

        params.put("adapterBasePackage", adapterBasePackage);
        params.put("adapterBasePath", adapterBasePath);
        params.put("adapterPackage", adapterPackage);
        params.put("documentPackage", documentPackage);
        params.put("repositoryPackage", repositoryPackage);
        params.put("adapterPackagePath", adapterPackage.replace('.', '/'));
        params.put("documentPackagePath", documentPackage.replace('.', '/'));
        params.put("repositoryPackagePath", repositoryPackage.replace('.', '/'));
        params.put("adapterDocumentClass", normalizedName + "Document");
        params.put("adapterRepositoryInterface", normalizedName + "MongoRepository");
        params.put("adapterAdapterClass", normalizedName + "RepositoryAdapter");
        params.put("domainModelPackage", domainModelPackage);
        params.put("domainGatewayPackage", domainGatewayPackage);
        params.put("domainModelImport", domainModelPackage + "." + normalizedName);
        params.put("domainGatewayImport", domainGatewayPackage + "." + normalizedName + "Repository");
        params.put("domainGatewayInterface", normalizedName + "Repository");
        params.put("adapterCollectionName", normalizedName.toUpperCase(Locale.ROOT));
        params.put("modelPackage", domainModelPackage);
        params.put("modelPackagePath", modelPackagePath);
        params.put("gatewayPackage", domainGatewayPackage);
        params.put("gatewayPackagePath", gatewayPackagePath);
        params.put("gatewayCrud", true);
        params.put("gatewayInstanceName", adapterVariableName);
        params.put("gatewayListInstanceName", adapterVariableName + "List");
    }

    private void populateS3Params(Map<String, Object> params, String normalizedName) {
        String adapterBasePackage = basePackage + ".infrastructure.adapter.s3";
        params.put("adapterBasePackage", adapterBasePackage);
        params.put("adapterBasePath", adapterBasePackage.replace('.', '/'));
        params.put("adapterPackage", adapterBasePackage + ".adapter");
        params.put("adapterPackagePath", (adapterBasePackage + ".adapter").replace('.', '/'));
        String configPackage = adapterBasePackage + ".config";
        params.put("configPackage", configPackage);
        params.put("configPackagePath", configPackage.replace('.', '/'));
        String configModelPackage = configPackage + ".model";
        params.put("configModelPackage", configModelPackage);
        params.put("configModelPackagePath", configModelPackage.replace('.', '/'));
        String helperPackage = adapterBasePackage + ".helper";
        params.put("operationsPackage", helperPackage);
        params.put("operationsPackagePath", helperPackage.replace('.', '/'));
        params.put("s3AdapterClass", normalizedName + "S3Adapter");
        params.put("s3ConfigClass", "S3Config");
        params.put("s3ConfigPackage", configPackage);
        params.put("s3PropertiesClass", "S3ConnectionProperties");
        params.put("s3PropertiesPackage", configModelPackage);
        params.put("s3OperationsClass", "S3Operations");
    }

    /**
     * Ensure the domain model Java class exists; if not, generate it using the project's domain-model template (in-process).
     */
    private void createDomainModel(Path projectPath, Map<String, Object> params) throws MojoExecutionException {
        String modelPackagePath = (String) params.get("modelPackagePath");
        String modelClassName = (String) params.get("modelClassName");
        Path modelFile = projectPath.resolve("src/main/java").resolve(modelPackagePath).resolve(modelClassName + ".java");
        if (Files.exists(modelFile)) {
            getLog().info("Domain model " + modelClassName + " already exists at " + modelFile.toAbsolutePath());
            return;
        }

        getLog().info("Domain model " + modelClassName + " not found. Generating using domain-model template in-process");
        try {
            Map<String, Object> dmParams = new HashMap<>(renderer.defaultParams(projectName, basePackage));
            String modelDirectorySegment = modelClassName.toLowerCase(Locale.ROOT);
            String modelPackage = basePackage + ".domain.model." + modelDirectorySegment;
            String gatewayPackage = modelPackage + ".gateways";

            dmParams.put("modelClassName", modelClassName);
            dmParams.put("modelPackage", modelPackage);
            dmParams.put("modelPackagePath", modelPackage.replace('.', '/'));
            dmParams.put("gatewayPackage", gatewayPackage);
            dmParams.put("gatewayPackagePath", gatewayPackage.replace('.', '/'));
            dmParams.put("modelDirectorySegment", modelDirectorySegment);
            dmParams.put("enhancedDomain", Boolean.FALSE);

            TemplateDefinition definition = TemplateUtils.loadDefinition(renderer, "templates/domain-model/definition.json", "domain model");
            TemplateUtils.applyDefinition(renderer, definition, dmParams, projectPath, "Error generating the domain model", p ->
                    getLog().warn(p + " already exists. Skipping generation."));

            getLog().info("Domain model " + modelClassName + " generated at: " + projectPath.toAbsolutePath());
        } catch (Exception e) {
            throw new MojoExecutionException("Error generating domain model from template", e);
        }
    }
}
