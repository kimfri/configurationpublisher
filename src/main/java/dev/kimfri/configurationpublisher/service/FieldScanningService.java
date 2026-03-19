package dev.kimfri.configurationpublisher.service;

import dev.kimfri.configurationpublisher.dto.AnnotationResultDto;
import dev.kimfri.configurationpublisher.repository.FieldScanningRepository;
import org.springframework.stereotype.Service;

import java.lang.annotation.Annotation;
import java.util.List;

@Service
public class FieldScanningService {

  private final FieldScanningRepository fieldScanningRepository;

  public FieldScanningService(FieldScanningRepository fieldScanningRepository) {
    this.fieldScanningRepository = fieldScanningRepository;
  }

  public List<AnnotationResultDto> getAllByAnnotation(Class<? extends Annotation> annotationClass) {
    return fieldScanningRepository.getAllByAnnotation(annotationClass)
        .stream()
        .map(result -> new AnnotationResultDto(
            result.getClassName(),
            result.getFieldName(),
            result.getDescription()
        ))
        .toList();
  }
}
