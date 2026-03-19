package dev.kimfri.configurationpublisher.repository;

import dev.kimfri.configurationpublisher.model.AnnotationResult;

import java.lang.annotation.Annotation;
import java.util.List;

public interface FieldScanningRepository {
  List<AnnotationResult> getAllByAnnotation(Class<? extends Annotation> annotationClass);
}
