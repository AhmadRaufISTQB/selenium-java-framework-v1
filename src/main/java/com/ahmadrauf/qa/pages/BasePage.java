package com.ahmadrauf.qa.pages;

import com.ahmadrauf.qa.config.Config;
import com.ahmadrauf.qa.pages.components.Header;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared behaviour for page objects. Every interaction waits explicitly for the element to be
 * ready, so tests never need sleeps. Page objects wait for states; tests make the assertions.
 */
public abstract class BasePage {

  protected final WebDriver driver;
  protected final WebDriverWait wait;
  public final Header header;

  protected BasePage(WebDriver driver) {
    this.driver = driver;
    this.wait = new WebDriverWait(driver, Config.explicitWait());
    // Lists re-render after filtering: retry instead of failing on a replaced element.
    this.wait.ignoring(StaleElementReferenceException.class);
    this.header = new Header(driver, wait);
  }

  /** Finds elements by their stable {@code data-testid} attribute. */
  public static By testId(String id) {
    return By.cssSelector("[data-testid='" + id + "']");
  }

  protected void open(String path) {
    driver.get(Config.baseUrl() + path);
  }

  protected WebElement visible(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected void click(By locator) {
    wait.until(
        d -> {
          WebElement element = d.findElement(locator);
          if (!element.isDisplayed() || !element.isEnabled()) return false;
          element.click();
          return true;
        });
  }

  protected void type(By locator, String text) {
    WebElement field = visible(locator);
    field.clear();
    field.sendKeys(text);
  }

  protected void selectByValue(By locator, String value) {
    new Select(visible(locator)).selectByValue(value);
  }

  protected String textOf(By locator) {
    return visible(locator).getText().trim();
  }

  protected List<String> textsOf(By locator) {
    return driver.findElements(locator).stream().map(e -> e.getText().trim()).toList();
  }

  protected boolean isDisplayed(By locator) {
    List<WebElement> found = driver.findElements(locator);
    return !found.isEmpty() && found.getFirst().isDisplayed();
  }

  protected void waitForText(By locator, String expected) {
    wait.until(ExpectedConditions.textToBe(locator, expected));
  }

  protected void waitForCount(By locator, int count) {
    wait.until(d -> d.findElements(locator).size() == count);
  }

  /** Waits for any condition, e.g. {@code waitUntil(d -> d.getCurrentUrl().contains("/cart"))}. */
  public <T> T waitUntil(Function<WebDriver, T> condition) {
    return wait.until(condition);
  }

  public String currentUrl() {
    return driver.getCurrentUrl();
  }

  public String heading() {
    return textOf(By.tagName("h1"));
  }

  public String toast() {
    return textOf(testId("toast"));
  }
}
