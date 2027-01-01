package com.ahmadrauf.qa.reporting;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Evidence attached to the Allure report when a UI test fails. */
public final class Attachments {

  private Attachments() {}

  public static void failureEvidence(WebDriver driver) {
    try {
      byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
      Allure.addAttachment("Screenshot", "image/png", new ByteArrayInputStream(png), ".png");
      Allure.addAttachment("Page URL", "text/plain", driver.getCurrentUrl());
      Allure.addAttachment(
          "Page source",
          "text/html",
          new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)),
          ".html");
    } catch (RuntimeException e) {
      // Evidence is best-effort: never hide the real failure behind a reporting error.
      Allure.addAttachment("Evidence error", "text/plain", e.toString());
    }
  }
}
