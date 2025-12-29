package com.gft.scaffold.plugin.factory.common;

import com.gft.scaffold.plugin.factory.dependency.DependencySet;
import com.gft.scaffold.plugin.factory.model.PomDependency;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PomUpdater {

    /* ========= Public API ========= */

    public static void ensureDependencies(Path projectPath, List<PomDependency> deps)
            throws IOException {
        if (deps == null || deps.isEmpty()) return;
        update(projectPath, deps, false);
    }

    public static void ensureBoms(Path projectPath, List<PomDependency> boms)
            throws IOException {
        if (boms == null || boms.isEmpty()) return;
        update(projectPath, boms, true);
    }

    public static void ensureFromCatalog(Path projectPath, DependencySet set) throws IOException {
        ensureBoms(projectPath, set.getBoms());
        ensureDependencies(projectPath, set.getDependencies());
    }
    /* ========= Core ========= */

    private static void update(Path projectPath, List<PomDependency> deps, boolean bom)
            throws IOException {

        Path pom = projectPath.resolve("pom.xml");
        if (!Files.exists(pom)) return;

        String original = Files.readString(pom, StandardCharsets.UTF_8);
        String updated = original;

        for (PomDependency dep : deps) {
            if (!contains(updated, dep)) {
                updated = bom
                        ? insertBom(updated, dep)
                        : insertDependency(updated, dep);
            }
        }

        if (!updated.equals(original)) {
            Files.writeString(pom, updated, StandardCharsets.UTF_8);
        }
    }

    /* ========= Insert ========= */

    private static String insertDependency(String pom, PomDependency dep) {
        String snippet = render(dep, 8);

        int depMgmtOpen = pom.indexOf("<dependencyManagement>");
        int depMgmtClose = depMgmtOpen != -1
                ? pom.indexOf("</dependencyManagement>", depMgmtOpen)
                : -1;

        int idx = -1;
        int from = 0;
        while (true) {
            int next = pom.indexOf("</dependencies>", from);
            if (next == -1) break;

            boolean insideMgmt =
                    depMgmtOpen != -1 &&
                            depMgmtClose != -1 &&
                            next > depMgmtOpen &&
                            next < depMgmtClose;

            if (!insideMgmt) idx = next;
            from = next + 1;
        }

        if (idx != -1) {
            return pom.substring(0, idx) + snippet + pom.substring(idx);
        }

        return pom.replaceFirst(
                "</project>",
                "    <dependencies>\n" + snippet + "    </dependencies>\n\n</project>"
        );
    }

    private static String insertBom(String pom, PomDependency bom) {
        String snippet = render(bom, 12);

        int open = pom.indexOf("<dependencyManagement>");
        if (open != -1) {
            int close = pom.indexOf("</dependencyManagement>", open);
            int deps = pom.indexOf("<dependencies>", open);

            if (deps != -1 && deps < close) {
                int end = pom.indexOf("</dependencies>", deps);
                return pom.substring(0, end) + snippet + pom.substring(end);
            }

            return pom.substring(0, close) +
                    "        <dependencies>\n" +
                    snippet +
                    "        </dependencies>\n" +
                    pom.substring(close);
        }

        return pom.replaceFirst(
                "</project>",
                "    <dependencyManagement>\n" +
                        "        <dependencies>\n" +
                        snippet +
                        "        </dependencies>\n" +
                        "    </dependencyManagement>\n\n</project>"
        );
    }

    /* ========= Helpers ========= */

    private static boolean contains(String pom, PomDependency dep) {
        return pom.contains("<groupId>" + dep.getGroupId() + "</groupId>")
                && pom.contains("<artifactId>" + dep.getArtifactId() + "</artifactId>");
    }

    private static String render(PomDependency dep, int indent) {
        String pad = " ".repeat(indent);
        StringBuilder sb = new StringBuilder();

        sb.append(pad).append("<dependency>\n");
        sb.append(pad).append("    <groupId>").append(dep.getGroupId()).append("</groupId>\n");
        sb.append(pad).append("    <artifactId>").append(dep.getArtifactId()).append("</artifactId>\n");

        if (dep.getVersion() != null)
            sb.append(pad).append("    <version>").append(dep.getVersion()).append("</version>\n");
        if (dep.getType() != null)
            sb.append(pad).append("    <type>").append(dep.getType()).append("</type>\n");
        if (dep.getScope() != null)
            sb.append(pad).append("    <scope>").append(dep.getScope()).append("</scope>\n");

        sb.append(pad).append("</dependency>\n");
        return sb.toString();
    }
}
