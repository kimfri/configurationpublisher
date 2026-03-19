package dev.kimfri.configurationpublisher.repository.impl;

import dev.kimfri.configurationpublisher.entities.FieldAnnotationScanner;
import dev.kimfri.configurationpublisher.model.AnnotationResult;
import dev.kimfri.configurationpublisher.repository.FieldScanningRepository;
import org.springframework.stereotype.Repository;

import java.lang.annotation.Annotation;
import java.util.List;

@Repository
public class FieldScanningRepositoryImpl implements FieldScanningRepository {

  FieldAnnotationScanner fieldAnnotationScanner;

  public FieldScanningRepositoryImpl(FieldAnnotationScanner fieldAnnotationScanner) {
    this.fieldAnnotationScanner = fieldAnnotationScanner;
  }

  @Override
  public List<AnnotationResult> getAllByAnnotation(Class<? extends Annotation> annotationClass) {
    try {
      return fieldAnnotationScanner.scan(annotationClass, "dev.kimfri");
    } catch (Exception e) {
      throw new RuntimeException("Failed to scan classpath for annotations", e);
    }
  }
}
