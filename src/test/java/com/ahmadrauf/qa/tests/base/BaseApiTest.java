package com.ahmadrauf.qa.tests.base;

import com.ahmadrauf.qa.api.StoreApiClient;
import com.ahmadrauf.qa.api.models.NewUser;
import com.ahmadrauf.qa.data.TestData;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Gives every test its own API client and its own freshly registered user.
 * State is held per thread because tests run in parallel on the same class instance.
 */
public abstract class BaseApiTest {

  private static final ThreadLocal<StoreApiClient> API = new ThreadLocal<>();
  private static final ThreadLocal<StoreApiClient> USER_API = new ThreadLocal<>();
  private static final ThreadLocal<NewUser> USER = new ThreadLocal<>();

  @BeforeMethod(alwaysRun = true)
  public void setUpApi() {
    API.set(new StoreApiClient());
    USER_API.remove();
    USER.remove();
  }

  @AfterMethod(alwaysRun = true)
  public void tearDownApi() {
    API.remove();
    USER_API.remove();
    USER.remove();
  }

  /** API client with no session. */
  protected StoreApiClient api() {
    return API.get();
  }

  /** A new account, registered on first use and unique to this test. */
  protected NewUser user() {
    if (USER.get() == null) {
      NewUser user = TestData.newUser();
      new StoreApiClient().register(user).then().statusCode(201);
      USER.set(user);
    }
    return USER.get();
  }

  /** API client signed in as {@link #user()}: seed and verify data behind the UI. */
  protected StoreApiClient userApi() {
    if (USER_API.get() == null) {
      StoreApiClient client = new StoreApiClient();
      NewUser user = user();
      client.login(user.email(), user.password()).then().statusCode(200);
      USER_API.set(client);
    }
    return USER_API.get();
  }
}
