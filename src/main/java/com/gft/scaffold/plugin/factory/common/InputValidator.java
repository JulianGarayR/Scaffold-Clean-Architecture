package com.gft.scaffold.plugin.factory.common;

import org.apache.maven.plugin.MojoExecutionException;

import java.util.Objects;

/**
 * Utility to centralize validation of common mojo input parameters.
 */
public final class InputValidator {

    private InputValidator() {
        // utility
    }

    /**
     * Validates projectName, basePackage and returns a normalized outputDirectory (never null/blank).
     */
    public static String validateCommon(String projectName, String basePackage, String outputDirectory)
            throws MojoExecutionException {
        if (projectName == null || projectName.trim().isEmpty()) {
            throw new MojoExecutionException("Project name cannot be empty");
        }
        if (basePackage == null || !basePackage.matches("[a-zA-Z_][a-zA-Z0-9_.]*")) {
            throw new MojoExecutionException("Base package is not valid: " + basePackage);
        }
        if (outputDirectory == null || outputDirectory.isBlank()) {
            outputDirectory = System.getProperty("user.dir");
        }
        return outputDirectory;
    }

    /**
     * Validates common inputs plus adapter-specific type and name.
     * Returns normalized outputDirectory.
     */
    public static String validateAdapterInputs(String projectName,
                                               String basePackage,
                                               String outputDirectory,
                                               String adapterType,
                                               String adapterName) throws MojoExecutionException {
        outputDirectory = validateCommon(projectName, basePackage, outputDirectory);
        if (adapterType == null || adapterType.trim().isEmpty()) {
            throw new MojoExecutionException("Adapter type cannot be empty");
        }
        if (adapterName == null || adapterName.isBlank()) {
            throw new MojoExecutionException("Adapter name cannot be empty");
        }
        return outputDirectory;
    }

    /**
     * Validates common inputs plus entry-point-specific type and name.
     * Returns normalized outputDirectory.
     */
    public static String validateEntryPointInputs(String projectName,
                                                  String basePackage,
                                                  String outputDirectory,
                                                  String entryPointType,
                                                  String entryPointName) throws MojoExecutionException {
        outputDirectory = validateCommon(projectName, basePackage, outputDirectory);
        if (entryPointType == null || entryPointType.trim().isEmpty()) {
            throw new MojoExecutionException("Entry point type cannot be empty");
        }
        if (entryPointName == null || entryPointName.trim().isEmpty()) {
            throw new MojoExecutionException("Entry point name cannot be empty");
        }
        return outputDirectory;
    }
}

