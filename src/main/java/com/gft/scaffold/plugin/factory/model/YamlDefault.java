package com.gft.scaffold.plugin.factory.model;

import lombok.Value;
import lombok.Builder;
import lombok.AllArgsConstructor;

import java.util.function.Predicate;

@Value
@Builder
@AllArgsConstructor
public class YamlDefault {
    String snippet;
    Predicate<String> marker;
}
