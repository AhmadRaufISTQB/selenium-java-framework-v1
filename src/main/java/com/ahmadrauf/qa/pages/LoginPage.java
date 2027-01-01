package com.ahmadrauf.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

  private static final By EMAIL = testId("login-email");
  private static final By PASSWORD = testId("login-password");
  private static final By SUBMIT = testId("login-submit");
  private static final By ERROR = testId("login-error");

  public LoginPage(WebDriver driver) {
    super(driver);
  }

  @Step("Open the sign-in page")
  public LoginPage open() {
    open("/login.html");
    visible(EMAIL);
    return this;
  }

  @Step("Sign in as {email}")
  public void signIn(String email, String password) {
    type(EMAIL, email);
    type(PASSWORD, password);
    click(SUBMIT);
  }

  public String error() {
    return textOf(ERROR);
  }
}
