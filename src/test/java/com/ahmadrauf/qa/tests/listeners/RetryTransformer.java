package com.ahmadrauf.qa.tests.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/** Applies {@link RetryAnalyzer} to every test without annotating each one. */
public class RetryTransformer implements IAnnotationTransformer {

  @Override
  public void transform(
      ITestAnnotation annotation,
      @SuppressWarnings("rawtypes") Class testClass,
      @SuppressWarnings("rawtypes") Constructor testConstructor,
      Method testMethod) {
    annotation.setRetryAnalyzer(RetryAnalyzer.class);
  }
}
