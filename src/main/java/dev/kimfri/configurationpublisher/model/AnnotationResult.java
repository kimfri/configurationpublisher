package dev.kimfri.configurationpublisher.model;

import java.util.Collections;
import java.util.List;

public class AnnotationResult {
  private final String className;
  private final String fieldName;
  private final List<String> description;

  public AnnotationResult(String className, String fieldName, List<String> description) {
    this.className   = className;
    this.fieldName   = fieldName;
    this.description = Collections.unmodifiableList(description);
  }

  public String getClassName()        { return className; }
  public String getFieldName()        { return fieldName; }
  public List<String> getDescription(){ return description; }

  @Override
  public String toString() {
    return "AnnotationResult{" +
        "className='" + className + "', " +
        "fieldName='" + fieldName + "', " +
        "description=" + description + "}";
  }
}