package dev.kimfri.configurationpublisher.dto;

import java.util.List;

public record AnnotationResultDto(
    String className,
    String fieldName,
    List<String> description
) {}
