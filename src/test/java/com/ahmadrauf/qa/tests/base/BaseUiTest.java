package com.ahmadrauf.qa.tests.base;

import com.ahmadrauf.qa.config.Config;
import com.ahmadrauf.qa.driver.DriverManager;
import com.ahmadrauf.qa.pages.CartPage;
import com.ahmadrauf.qa.pages.CheckoutPage;
import com.ahmadrauf.qa.pages.LoginPage;
import com.ahmadrauf.qa.pages.OrderPage;
import com.ahmadrauf.qa.pages.OrdersPage;
import com.ahmadrauf.qa.pages.ProductsPage;
import io.qameta.allure.Step;
import java.lang.reflect.Method;
import java.util.Map;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Opens a browser per test and, unless the test is marked {@link NoSession}, signs a fresh user
 * in through the API and puts the session straight into the browser, skipping the login form.
 */
public abstract class BaseUiTest extends BaseApiTest {

  @BeforeMethod(alwaysRun = true)
  public void setUpBrowser(Method method) {
    DriverManager.start();
    if (!method.isAnnotationPresent(NoSession.class)) {
      injectSession();
    }
  }

  @AfterMethod(alwaysRun = true)
  public void tearDownBrowser() {
    DriverManager.quit();
  }

  @Step("Sign in through the API and load the session into the browser")
  private void injectSession() {
    String token = userApi().token();
    driver().get(Config.baseUrl() + "/login.html");
    ((JavascriptExecutor) driver())
        .executeScript(
            "localStorage.setItem('lumen.token', arguments[0]);"
                + "localStorage.setItem('lumen.user', arguments[1]);",
            token,
            toJson(Map.of("email", user().email(), "name", user().name())));
  }

  private static String toJson(Map<String, String> map) {
    StringBuilder sb = new StringBuilder("{");
    map.forEach(
        (k, v) -> {
          if (sb.length() > 1) sb.append(',');
          sb.append('"').append(k).append("\":\"").append(v.replace("\"", "\\\"")).append('"');
        });
    return sb.append('}').toString();
  }

  protected WebDriver driver() {
    return DriverManager.driver();
  }

  protected LoginPage loginPage() {
    return new LoginPage(driver());
  }

  protected ProductsPage productsPage() {
    return new ProductsPage(driver());
  }

  protected CartPage cartPage() {
    return new CartPage(driver());
  }

  protected CheckoutPage checkoutPage() {
    return new CheckoutPage(driver());
  }

  protected OrderPage orderPage() {
    return new OrderPage(driver());
  }

  protected OrdersPage ordersPage() {
    return new OrdersPage(driver());
  }
}
