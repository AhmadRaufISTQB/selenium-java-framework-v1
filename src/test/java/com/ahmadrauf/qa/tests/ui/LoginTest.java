package com.ahmadrauf.qa.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.NewUser;
import com.ahmadrauf.qa.config.Config;
import com.ahmadrauf.qa.pages.LoginPage;
import com.ahmadrauf.qa.tests.base.BaseUiTest;
import com.ahmadrauf.qa.tests.base.NoSession;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Storefront")
@Feature("Sign in")
@Owner("Ahmad Rauf")
public class LoginTest extends BaseUiTest {

  @NoSession
  @Test(groups = {"smoke", "regression", "ui"}, description = "Signs in, shows the account name and signs out")
  @Severity(SeverityLevel.BLOCKER)
  public void signsInAndOut() {
    NewUser user = user();
    LoginPage login = loginPage().open();
    login.signIn(user.email(), user.password());

    login.waitUntil(d -> d.getCurrentUrl().endsWith("/products.html"));
    assertThat(login.header.userName()).isEqualTo(user.name());

    login.header.signOut();
    login.waitUntil(d -> d.getCurrentUrl().endsWith("/login.html"));
  }

  @DataProvider(name = "rejectedSignIns")
  public Object[][] rejectedSignIns() {
    return new Object[][] {
      {"wrong password", Config.standardUserEmail(), "wrong-password", "Email or password is incorrect"},
      {"unknown email", "nobody@lumen.test", "whatever1", "Email or password is incorrect"},
      {"locked account", Config.lockedUserEmail(), Config.standardUserPassword(), "This account is locked"},
    };
  }

  @NoSession
  @Test(
      groups = {"regression", "ui"},
      dataProvider = "rejectedSignIns",
      description = "Shows an error and stays signed out for bad credentials")
  public void rejectsBadCredentials(String caseName, String email, String password, String message) {
    LoginPage login = loginPage().open();
    login.signIn(email, password);

    assertThat(login.error()).as(caseName).isEqualTo(message);
    assertThat(login.currentUrl()).endsWith("/login.html");
  }

  @NoSession
  @Test(groups = {"regression", "ui"}, description = "Sends a signed-out visitor to sign in, then back")
  public void returnsToRequestedPage() {
    NewUser user = user();
    driver().get(Config.baseUrl() + "/orders.html");
    LoginPage login = loginPage();
    login.waitUntil(d -> d.getCurrentUrl().endsWith("/login.html?next=%2Forders.html"));

    login.signIn(user.email(), user.password());
    login.waitUntil(d -> d.getCurrentUrl().endsWith("/orders.html"));
    assertThat(login.heading()).isEqualTo("Your orders");
  }
}
