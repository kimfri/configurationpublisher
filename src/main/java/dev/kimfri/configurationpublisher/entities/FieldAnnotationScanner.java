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

  private static final String DOT_CLASS = ".class";
  private static final String DOT_JAR = ".jar";

  public List<AnnotationResult> scan(
      Class<? extends Annotation> annotationClass,
      String basePackage) throws Exception {

    List<AnnotationResult> results = new ArrayList<>();
    ClassLoader loader = Thread.currentThread().getContextClassLoader();
    String packagePath = basePackage.replace('.', '/');

    for (URL url : collectUrls(loader)) {
      String urlStr = url.toString();

      if (urlStr.endsWith(DOT_JAR)) {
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
      if (current instanceof URLClassLoader urlClassLoader) {
        urls.addAll(Arrays.asList(urlClassLoader.getURLs()));
      }
      current = current.getParent();
    }

    // Java 9+ fallback
    if (urls.isEmpty()) {
      for (String entry : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
        try {
          urls.add(new File(entry).toURI().toURL());
        } catch (Exception _) {
          // ignore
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

        if (name.endsWith(DOT_CLASS)
            && !name.contains("$")
            && (packagePath.isEmpty() || name.startsWith(packagePath))) {

          String className = name.replace('/', '.').replace(DOT_CLASS, "");
          processClass(className, annotationClass, loader, results);
        }
      }
    } catch (Exception _) {
      // ignored
    }
  }

  private void processClass(String className,
                            Class<? extends Annotation> annotationClass,
                            ClassLoader loader,
                            List<AnnotationResult> results) {
    try {
      Class<?> current = Class.forName(className, false, loader);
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

    } catch (ClassNotFoundException | NoClassDefFoundError | UnsupportedClassVersionError _) {
      // ignored
    }
  }

  private List<String> readDescription(Annotation annotation,
                                       Class<? extends Annotation> annotationClass) {
    try {
      Method descMethod = annotationClass.getMethod("description");
      Object value = descMethod.invoke(annotation);

      if (value instanceof String[] values) return Arrays.asList( values);
      if (value instanceof String values) return Collections.singletonList(values);

    } catch (ReflectiveOperationException _) {
      //ignored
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
      } else if (file.getName().endsWith(DOT_CLASS) && !file.getName().contains("$")) {
        String simpleName = file.getName().replace(DOT_CLASS, "");
        classes.add(packageName.isEmpty() ? simpleName : packageName + "." + simpleName);
      }
    }
    return classes;
  }
}
