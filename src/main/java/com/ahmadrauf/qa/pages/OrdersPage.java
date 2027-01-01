package com.ahmadrauf.qa.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OrdersPage extends BasePage {

  private static final By ROW = testId("order-row");

  public OrdersPage(WebDriver driver) {
    super(driver);
  }

  public OrdersPage waitForRows(int count) {
    waitForCount(ROW, count);
    return this;
  }

  public List<String> rows() {
    return textsOf(ROW);
  }
}
