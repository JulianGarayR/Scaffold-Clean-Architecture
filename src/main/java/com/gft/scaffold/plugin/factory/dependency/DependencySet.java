package com.gft.scaffold.plugin.factory.dependency;

import com.gft.scaffold.plugin.factory.model.PomDependency;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

@Getter
public final class DependencySet {

    private final List<PomDependency> dependencies;
    private final List<PomDependency> boms;

    public DependencySet(List<PomDependency> dependencies, List<PomDependency> boms) {
        this.dependencies = dependencies != null
                ? Collections.unmodifiableList(dependencies)
                : Collections.emptyList();

        this.boms = boms != null
                ? Collections.unmodifiableList(boms)
                : Collections.emptyList();
    }

    public static DependencySet empty() {
        return new DependencySet(Collections.emptyList(), Collections.emptyList());
    }
}
