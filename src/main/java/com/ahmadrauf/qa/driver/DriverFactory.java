package com.ahmadrauf.qa.driver;

import com.ahmadrauf.qa.config.Browser;
import com.ahmadrauf.qa.config.Config;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates a browser for the configured type, locally or on Selenium Grid.
 * Drivers are resolved by Selenium Manager, so no driver binaries are kept in the repo.
 */
public final class DriverFactory {

  private DriverFactory() {}

  public static WebDriver create() {
    Browser browser = Config.browser();
    Capabilities options = optionsFor(browser, Config.headless());
    String grid = Config.gridUrl();

    WebDriver driver = grid.isBlank() ? local(browser, options) : remote(grid, options);
    driver.manage().timeouts().pageLoadTimeout(Config.pageLoadTimeout());
    // Implicit waits stay at zero: mixing them with explicit waits causes unpredictable delays.
    driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    return driver;
  }

  private static WebDriver local(Browser browser, Capabilities options) {
    return switch (browser) {
      case CHROME -> new ChromeDriver((ChromeOptions) options);
      case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
      case EDGE -> new EdgeDriver((EdgeOptions) options);
    };
  }

  private static WebDriver remote(String gridUrl, Capabilities options) {
    try {
      return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException("Invalid grid.url: " + gridUrl, e);
    }
  }

  static Capabilities optionsFor(Browser browser, boolean headless) {
    return switch (browser) {
      case CHROME -> {
        ChromeOptions o = new ChromeOptions();
        if (headless) o.addArguments("--headless=new");
        o.addArguments("--window-size=1440,900", "--disable-dev-shm-usage", "--no-sandbox");
        o.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        yield o;
      }
      case FIREFOX -> {
        FirefoxOptions o = new FirefoxOptions();
        if (headless) o.addArguments("-headless");
        o.addArguments("--width=1440", "--height=900");
        yield o;
      }
      case EDGE -> {
        EdgeOptions o = new EdgeOptions();
        if (headless) o.addArguments("--headless=new");
        o.addArguments("--window-size=1440,900");
        yield o;
      }
    };
  }
}
