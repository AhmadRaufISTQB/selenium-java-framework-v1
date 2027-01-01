package com.ahmadrauf.qa.tests.listeners;

import com.ahmadrauf.qa.driver.DriverManager;
import com.ahmadrauf.qa.reporting.Attachments;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

/**
 * Right after a UI test fails, and before the browser closes, attaches a screenshot,
 * the URL and the page source to the Allure report.
 */
public class FailureEvidenceListener implements IInvokedMethodListener {

  @Override
  public void afterInvocation(IInvokedMethod method, ITestResult result) {
    if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE && DriverManager.hasDriver()) {
      Attachments.failureEvidence(DriverManager.driver());
    }
  }
}
