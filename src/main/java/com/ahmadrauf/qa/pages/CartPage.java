package com.ahmadrauf.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CartPage extends BasePage {

  private static final By LINE = testId("cart-line");
  private static final By SUBTOTAL = testId("cart-subtotal");
  private static final By EMPTY = testId("cart-empty");
  private static final By CHECKOUT = testId("checkout-button");

  public CartPage(WebDriver driver) {
    super(driver);
  }

  private static By line(String name) {
    return By.xpath(
        "//li[@data-testid='cart-line'][.//*[@data-testid='line-name' and normalize-space()='" + name + "']]");
  }

  @Step("Open the cart")
  public CartPage open() {
    open("/cart.html");
    waitUntil(d -> !d.findElements(LINE).isEmpty() || isDisplayed(EMPTY));
    return this;
  }

  @Step("Set quantity of \"{name}\" to {quantity}")
  public CartPage setQuantity(String name, int quantity) {
    WebElement input = visible(line(name)).findElement(testId("line-quantity"));
    input.sendKeys(Keys.chord(Keys.CONTROL, "a"), String.valueOf(quantity), Keys.TAB);
    return this;
  }

  @Step("Remove \"{name}\" from the cart")
  public CartPage remove(String name) {
    visible(line(name)).findElement(testId("line-remove")).click();
    return this;
  }

  @Step("Go to checkout")
  public void checkout() {
    click(CHECKOUT);
  }

  public CartPage waitForLines(int count) {
    waitForCount(LINE, count);
    return this;
  }

  public CartPage waitForSubtotal(String subtotal) {
    waitForText(SUBTOTAL, subtotal);
    return this;
  }

  public String lineTotal(String name) {
    return visible(line(name)).findElement(testId("line-total")).getText().trim();
  }

  public String subtotal() {
    return textOf(SUBTOTAL);
  }

  public boolean isEmptyStateShown() {
    return isDisplayed(EMPTY);
  }

  public boolean isCheckoutShown() {
    return isDisplayed(CHECKOUT);
  }
}
