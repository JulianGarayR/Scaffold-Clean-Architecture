package com.gft.scaffold.plugin.factory.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.maven.plugin.MojoExecutionException;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Utility to resolve the project path used by multiple Mojos.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProjectPathResolver {

    public static Path resolveProjectPath(String outputDirectory, String projectName) throws MojoExecutionException {
        return resolveProjectPath(outputDirectory, projectName, false);
    }

    /**
     * Resolve the project path. If checkPom is true, attempt to preserve the behavior
     * that checks for pom.xml in the base directory and in the child named projectName.
     */
    public static Path resolveProjectPath(String outputDirectory, String projectName, boolean checkPom)
            throws MojoExecutionException {
        if (projectName == null || projectName.trim().isEmpty()) {
            throw new MojoExecutionException("Project name cannot be empty");
        }
        if (outputDirectory == null || outputDirectory.isBlank()) {
            outputDirectory = System.getProperty("user.dir");
        }

        Path basePath = Path.of(outputDirectory);

        if (!checkPom) {
            Path projectPath = basePath;
            if (projectPath.getFileName() == null || !projectPath.getFileName().toString().equalsIgnoreCase(projectName)) {
                projectPath = projectPath.resolve(projectName);
            }
            if (!Files.exists(projectPath)) {
                throw new MojoExecutionException("Project does not exist at: " + projectPath.toAbsolutePath());
            }
            return projectPath;
        } else {
            Path basePom = basePath.resolve("pom.xml");
            boolean baseMatchesName = basePath.getFileName() != null
                    && basePath.getFileName().toString().equalsIgnoreCase(projectName);

            if (baseMatchesName && Files.exists(basePom)) {
                return basePath;
            }

            Path namedChild = basePath.resolve(projectName);
            if (Files.exists(namedChild.resolve("pom.xml"))) {
                return namedChild;
            }

            if (Files.exists(basePom)) {
                return basePath;
            }

            throw new MojoExecutionException("Project does not exist at: " + namedChild.toAbsolutePath());
        }
    }
}

