package com.ahmadrauf.qa.tests.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.ErrorResponse;
import com.ahmadrauf.qa.api.models.LoginResponse;
import com.ahmadrauf.qa.api.models.NewUser;
import com.ahmadrauf.qa.config.Config;
import com.ahmadrauf.qa.data.TestData;
import com.ahmadrauf.qa.tests.base.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("API")
@Feature("Authentication")
@Owner("Ahmad Rauf")
public class AuthApiTest extends BaseApiTest {

  @Test(groups = {"smoke", "regression", "api"}, description = "Registers a new account and signs in with it")
  @Story("Register and sign in")
  @Severity(SeverityLevel.BLOCKER)
  public void registersAndSignsIn() {
    NewUser user = TestData.newUser();

    Response registered = api().register(user);
    assertThat(registered.statusCode()).isEqualTo(201);
    assertThat(registered.jsonPath().getString("user.email")).isEqualTo(user.email());

    Response login = api().login(user.email(), user.password());
    assertThat(login.statusCode()).isEqualTo(200);
    LoginResponse body = login.as(LoginResponse.class);
    assertThat(body.token()).matches("tok_[a-f0-9]{32}");
    assertThat(body.user().name()).isEqualTo(user.name());
  }

  @Test(groups = {"regression", "api"}, description = "Rejects a wrong password and a locked account")
  @Severity(SeverityLevel.CRITICAL)
  public void rejectsBadCredentials() {
    Response wrong = api().login(Config.standardUserEmail(), "not-the-password");
    assertThat(wrong.statusCode()).isEqualTo(401);
    assertThat(wrong.as(ErrorResponse.class).error()).isEqualTo("Email or password is incorrect");
    assertThat(api().token()).isNull();

    Response locked = api().login(Config.lockedUserEmail(), Config.standardUserPassword());
    assertThat(locked.statusCode()).isEqualTo(403);
    assertThat(locked.as(ErrorResponse.class).error()).isEqualTo("This account is locked");
  }

  @DataProvider(name = "invalidRegistrations", parallel = true)
  public Object[][] invalidRegistrations() {
    return new Object[][] {
      {"an invalid email", TestData.newUserWith(null, "not-an-email", null), "email"},
      {"a short password", TestData.newUserWith(null, null, "short"), "password"},
      {"a blank name", TestData.newUserWith("   ", null, null), "name"},
    };
  }

  @Test(
      groups = {"regression", "api"},
      dataProvider = "invalidRegistrations",
      description = "Rejects invalid registration details")
  public void rejectsInvalidRegistration(String caseName, NewUser user, String field) {
    Response res = api().register(user);
    assertThat(res.statusCode()).as(caseName).isEqualTo(400);
    ErrorResponse error = res.as(ErrorResponse.class);
    assertThat(error.error()).isEqualTo("Validation failed");
    assertThat(error.details()).as(caseName).containsKey(field);
  }

  @Test(groups = {"regression", "api"}, description = "Rejects registering the same email twice")
  public void rejectsDuplicateEmail() {
    NewUser existing = user();
    Response again = api().register(TestData.newUserWith("Someone Else", existing.email(), null));
    assertThat(again.statusCode()).isEqualTo(409);
    assertThat(again.as(ErrorResponse.class).error()).isEqualTo("Email already registered");
  }
}
