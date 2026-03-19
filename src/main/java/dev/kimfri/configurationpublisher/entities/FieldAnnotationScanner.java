package dev.kimfri.configurationpublisher.entities;

import dev.kimfri.configurationpublisher.model.AnnotationResult;
import org.springframework.stereotype.Component;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

@Component
public class FieldAnnotationScanner {

  public List<AnnotationResult> scan(
      Class<? extends Annotation> annotationClass,
      String basePackage) throws Exception {

    List<AnnotationResult> results = new ArrayList<>();
    ClassLoader loader = Thread.currentThread().getContextClassLoader();
    String packagePath = basePackage.replace('.', '/');

    for (URL url : collectUrls(loader)) {
      String urlStr = url.toString();

      if (urlStr.endsWith(".jar")) {
        scanJar(url, packagePath, annotationClass, loader, results);
      } else {
        File directory = new File(url.toURI());
        if (directory.exists() && directory.isDirectory()) {
          File base = basePackage.isEmpty() ? directory : new File(directory, packagePath);
          if (base.exists()) {
            for (String className : findClassesInDirectory(base, basePackage)) {
              processClass(className, annotationClass, loader, results);
            }
          }
        }
      }
    }

    return results;
  }

  private List<URL> collectUrls(ClassLoader loader) {
    List<URL> urls = new ArrayList<>();
    ClassLoader current = loader;

    while (current != null) {
      if (current instanceof URLClassLoader) {
        urls.addAll(Arrays.asList(((URLClassLoader) current).getURLs()));
      }
      current = current.getParent();
    }

    // Java 9+ fallback
    if (urls.isEmpty()) {
      for (String entry : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
        try {
          urls.add(new File(entry).toURI().toURL());
        } catch (Exception ignored) {
        }
      }
    }

    return urls;
  }

  private void scanJar(URL jarUrl,
                       String packagePath,
                       Class<? extends Annotation> annotationClass,
                       ClassLoader loader,
                       List<AnnotationResult> results) {

    try (JarFile jar = new JarFile(new File(jarUrl.toURI()))) {
      Enumeration<JarEntry> entries = jar.entries();

      while (entries.hasMoreElements()) {
        JarEntry entry = entries.nextElement();
        String name = entry.getName();

        if (name.endsWith(".class")
            && !name.contains("$")
            && (packagePath.isEmpty() || name.startsWith(packagePath))) {

          String className = name.replace('/', '.').replace(".class", "");
          processClass(className, annotationClass, loader, results);
        }
      }
    } catch (Exception ignored) {
    }
  }

  private void processClass(String className,
                            Class<? extends Annotation> annotationClass,
                            ClassLoader loader,
                            List<AnnotationResult> results) {
    try {
      Class<?> clazz = Class.forName(className, false, loader);

      // Traversera hela klasshierarkin för att få med ärvda fält
      Class<?> current = clazz;
      while (current != null && current != Object.class) {
        for (Field field : current.getDeclaredFields()) {
          Annotation annotation = field.getAnnotation(annotationClass);

          if (annotation != null) {
            List<String> descriptions = readDescription(annotation, annotationClass);
            results.add(new AnnotationResult(className, field.getName(), descriptions));
          }
        }
        current = current.getSuperclass();
      }

    } catch (ClassNotFoundException | NoClassDefFoundError | UnsupportedClassVersionError ignored) {
    }
  }

  private List<String> readDescription(Annotation annotation,
                                       Class<? extends Annotation> annotationClass) {
    try {
      Method descMethod = annotationClass.getMethod("description");
      Object value = descMethod.invoke(annotation);

      if (value instanceof String[]) return Arrays.asList((String[]) value);
      if (value instanceof String) return Collections.singletonList((String) value);

    } catch (ReflectiveOperationException ignored) {
    }

    return Collections.emptyList();
  }

  private List<String> findClassesInDirectory(File directory, String packageName) {
    List<String> classes = new ArrayList<>();
    File[] files = directory.listFiles();
    if (files == null) return classes;

    for (File file : files) {
      if (file.isDirectory()) {
        String sub = packageName.isEmpty() ? file.getName() : packageName + "." + file.getName();
        classes.addAll(findClassesInDirectory(file, sub));
      } else if (file.getName().endsWith(".class") && !file.getName().contains("$")) {
        String simpleName = file.getName().replace(".class", "");
        classes.add(packageName.isEmpty() ? simpleName : packageName + "." + simpleName);
      }
    }
    return classes;
  }
}
