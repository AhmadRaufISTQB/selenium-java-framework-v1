package com.ahmadrauf.qa.pages.components;

import static com.ahmadrauf.qa.pages.BasePage.testId;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The site header shown on every signed-in page. */
public class Header {

  private final WebDriver driver;
  private final WebDriverWait wait;

  public Header(WebDriver driver, WebDriverWait wait) {
    this.driver = driver;
    this.wait = wait;
  }

  public String userName() {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(testId("user-name"))).getText();
  }

  /** Waits until the cart badge shows {@code count}, then returns it. */
  public int waitForCartCount(int count) {
    wait.until(ExpectedConditions.textToBe(testId("cart-count"), String.valueOf(count)));
    return count;
  }

  public int cartCount() {
    return Integer.parseInt(driver.findElement(testId("cart-count")).getText());
  }

  @Step("Open the cart")
  public void openCart() {
    wait.until(ExpectedConditions.elementToBeClickable(testId("nav-cart"))).click();
  }

  @Step("Open order history")
  public void openOrders() {
    wait.until(ExpectedConditions.elementToBeClickable(testId("nav-orders"))).click();
  }

  @Step("Sign out")
  public void signOut() {
    wait.until(ExpectedConditions.elementToBeClickable(testId("logout"))).click();
  }
}
