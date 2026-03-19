package dev.kimfri.configurationpublisher.contoller;

import dev.kimfri.Configuration;
import dev.kimfri.Statistics;
import dev.kimfri.configurationpublisher.dto.AnnotationResultDto;
import dev.kimfri.configurationpublisher.service.FieldScanningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/annotation")
public class FieldScanningController {

  private final FieldScanningService fieldScanningService;

  public FieldScanningController(FieldScanningService fieldScanningService) {
    this.fieldScanningService = fieldScanningService;
  }

  @GetMapping("/statistics")
  public ResponseEntity<List<AnnotationResultDto>> getAllStatistics() {
    List<AnnotationResultDto> results = fieldScanningService.getAllByAnnotation(Statistics.class);
    return ResponseEntity.ok(results);
  }

  @GetMapping("/configuration")
  public ResponseEntity<List<AnnotationResultDto>> getAllConfigurations() {
    List<AnnotationResultDto> results = fieldScanningService.getAllByAnnotation(Configuration.class);
    return ResponseEntity.ok(results);
  }
}
