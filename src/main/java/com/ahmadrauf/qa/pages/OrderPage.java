package com.ahmadrauf.qa.pages;

import org.openqa.selenium.WebDriver;

/** Order confirmation and detail page. */
public class OrderPage extends BasePage {

  public OrderPage(WebDriver driver) {
    super(driver);
  }

  public OrderPage waitUntilLoaded() {
    waitUntil(d -> !d.findElement(testId("order-id")).getText().isBlank());
    return this;
  }

  private String field(String id) {
    return textOf(testId("order-" + id));
  }

  public String orderId() {
    return field("id");
  }

  public String status() {
    return field("status");
  }

  public String subtotal() {
    return field("subtotal");
  }

  public String shipping() {
    return field("shipping");
  }

  public String tax() {
    return field("tax");
  }

  public String total() {
    return field("total");
  }
}
