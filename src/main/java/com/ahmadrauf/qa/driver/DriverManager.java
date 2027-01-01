package com.ahmadrauf.qa.driver;

import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per test thread, so tests can run in parallel without sharing a browser.
 */
public final class DriverManager {

  private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

  private DriverManager() {}

  public static void start() {
    if (DRIVER.get() != null) {
      throw new IllegalStateException("A browser is already open on this thread");
    }
    DRIVER.set(DriverFactory.create());
  }

  public static WebDriver driver() {
    WebDriver driver = DRIVER.get();
    if (driver == null) {
      throw new IllegalStateException("No browser on this thread. Is the test extending BaseUiTest?");
    }
    return driver;
  }

  public static boolean hasDriver() {
    return DRIVER.get() != null;
  }

  public static void quit() {
    WebDriver driver = DRIVER.get();
    if (driver != null) {
      try {
        driver.quit();
      } finally {
        DRIVER.remove();
      }
    }
  }
}
