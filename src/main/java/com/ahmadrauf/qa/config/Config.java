package com.ahmadrauf.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Reads settings from {@code config/<env>.properties}, overridden by system properties
 * ({@code -Dbrowser=firefox}) and then by environment variables ({@code BROWSER=firefox}).
 * Everything has a sensible default, so a plain {@code mvn test} works on a fresh clone.
 */
public final class Config {

  private static final Properties FILE = load();

  private Config() {}

  private static Properties load() {
    String env = System.getProperty("env", System.getenv().getOrDefault("TEST_ENV", "local"));
    Properties props = new Properties();
    String path = "config/" + env + ".properties";
    try (InputStream in = Config.class.getClassLoader().getResourceAsStream(path)) {
      if (in == null) {
        throw new IllegalStateException("No configuration file found at " + path);
      }
      props.load(in);
      props.setProperty("env", env);
      return props;
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read " + path, e);
    }
  }

  private static String get(String key) {
    String sys = System.getProperty(key);
    if (sys != null && !sys.isBlank()) return sys;
    String envVar = System.getenv(key.toUpperCase().replace('.', '_'));
    if (envVar != null && !envVar.isBlank()) return envVar;
    String value = FILE.getProperty(key);
    if (value == null) throw new IllegalStateException("Missing configuration value: " + key);
    return value.trim();
  }

  public static String env() {
    return get("env");
  }

  public static String baseUrl() {
    return get("base.url");
  }

  /**
   * Where the test process reaches the API. Usually the same as {@link #baseUrl()}, but on Selenium
   * Grid the browsers see the store by its container name while the tests reach it on localhost.
   */
  public static String apiUrl() {
    String api = get("api.url");
    return api.isBlank() ? baseUrl() : api;
  }

  public static Browser browser() {
    return Browser.from(get("browser"));
  }

  public static boolean headless() {
    return Boolean.parseBoolean(get("headless"));
  }

  /** Selenium Grid URL; empty means run the browser locally. */
  public static String gridUrl() {
    return get("grid.url");
  }

  public static Duration explicitWait() {
    return Duration.ofSeconds(Long.parseLong(get("wait.explicit.seconds")));
  }

  public static Duration pageLoadTimeout() {
    return Duration.ofSeconds(Long.parseLong(get("wait.pageload.seconds")));
  }

  public static int retryCount() {
    return Integer.parseInt(get("retry.count"));
  }

  public static String standardUserEmail() {
    return get("user.standard.email");
  }

  public static String standardUserPassword() {
    return get("user.standard.password");
  }

  public static String lockedUserEmail() {
    return get("user.locked.email");
  }
}
