package com.gft.scaffold.plugin.factory.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Value;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Value
@Builder
@NoArgsConstructor(force = true)
public class TemplateDefinition {

    List<String> folders = Collections.emptyList();
    Map<String, String> files = Collections.emptyMap();

}
