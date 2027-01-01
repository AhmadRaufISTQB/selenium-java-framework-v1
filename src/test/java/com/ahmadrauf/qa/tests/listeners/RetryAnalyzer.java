package com.ahmadrauf.qa.tests.listeners;

import com.ahmadrauf.qa.config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@code retry.count} times (0 locally, 1 in CI). A test that passes
 * on retry is still visible in the report as retried, so flakiness is surfaced, not hidden.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

  private int attempts;

  @Override
  public boolean retry(ITestResult result) {
    return attempts++ < Config.retryCount();
  }
}
