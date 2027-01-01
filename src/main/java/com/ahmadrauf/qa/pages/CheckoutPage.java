package com.ahmadrauf.qa.pages;

import com.ahmadrauf.qa.api.models.Shipping;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

  private static final By SUBTOTAL = testId("checkout-subtotal");
  private static final By FORM_ERROR = testId("checkout-error");
  private static final By PLACE_ORDER = testId("place-order");

  public CheckoutPage(WebDriver driver) {
    super(driver);
  }

  @Step("Open checkout")
  public CheckoutPage open() {
    open("/checkout.html");
    visible(PLACE_ORDER);
    return this;
  }

  @Step("Enter shipping details and place the order")
  public void placeOrder(Shipping s) {
    fill("fullName", s.fullName());
    fill("address", s.address());
    fill("city", s.city());
    fill("zip", s.zip());
    click(PLACE_ORDER);
  }

  private void fill(String field, String value) {
    type(testId("ship-" + field), value == null ? "" : value);
  }

  /** Waits for the field error under {@code field} to read {@code message}. */
  public String waitForFieldError(String field, String message) {
    waitForText(testId("error-" + field), message);
    return message;
  }

  public String waitForFormError(String message) {
    waitForText(FORM_ERROR, message);
    return message;
  }

  public String waitForSubtotal(String subtotal) {
    waitForText(SUBTOTAL, subtotal);
    return subtotal;
  }
}
