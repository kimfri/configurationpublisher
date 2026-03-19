package dev.kimfri.configurationpublisher.contoller;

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
//@RequestMapping("/annotation")
@RequestMapping("/")
public class FieldScanningController {

  private final FieldScanningService fieldScanningService;

  public FieldScanningController(FieldScanningService fieldScanningService) {
    this.fieldScanningService = fieldScanningService;
  }

  @GetMapping()
  public ResponseEntity<List<AnnotationResultDto>> getAll() {
    List<AnnotationResultDto> results = fieldScanningService.getAllByAnnotation(Statistics.class);
    return ResponseEntity.ok(results);
  }
}
