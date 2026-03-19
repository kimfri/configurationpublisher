package dev.kimfri.configurationpublisher.contoller;

import dev.kimfri.Statistics;
import dev.kimfri.configurationpublisher.dto.AnnotationResultDto;
import dev.kimfri.configurationpublisher.service.FieldScanningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.Annotation;
import java.util.List;

@CrossOrigin
@RestController
//@RequestMapping("/annotation")
@RequestMapping("/")
public class FieldScanningController {

  private final FieldScanningService fieldScanningService;

  public FieldScanningController(FieldScanningService fieldScanningService) {
    this.fieldScanningService = fieldScanningService;
  }

  @GetMapping("/")
  public ResponseEntity<List<AnnotationResultDto>> getAll(
      @RequestHeader("X-Annotation-Name") String annotationName) {
    try {
      Class<?> clazz = Class.forName(annotationName);

      if (!clazz.isAnnotation()) {
        return ResponseEntity.badRequest().build();
      }

      Class<? extends Annotation> annotationClass =
          (Class<? extends Annotation>) clazz;

      return ResponseEntity.ok(fieldScanningService.getAllByAnnotation(annotationClass));

    } catch (ClassNotFoundException e) {
      return ResponseEntity.notFound().build();
    }
  }
}
