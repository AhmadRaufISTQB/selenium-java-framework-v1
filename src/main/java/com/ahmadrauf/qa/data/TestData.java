package com.ahmadrauf.qa.data;

import com.ahmadrauf.qa.api.models.NewUser;
import com.ahmadrauf.qa.api.models.Shipping;
import java.util.Locale;
import net.datafaker.Faker;

/**
 * Generates valid, unique test data. A new account per test keeps tests independent,
 * so they can run in parallel without sharing a cart.
 */
public final class TestData {

  private static final Faker FAKER = new Faker(Locale.US);

  private TestData() {}

  public static NewUser newUser() {
    String first = FAKER.name().firstName().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    String unique = FAKER.regexify("[a-z0-9]{10}");
    return new NewUser(
        FAKER.name().fullName(),
        "qa." + first + "." + unique + "@lumen.test",
        "Qa1!" + FAKER.regexify("[A-Za-z0-9]{10}"));
  }

  public static NewUser newUserWith(String name, String email, String password) {
    NewUser base = newUser();
    return new NewUser(
        name != null ? name : base.name(),
        email != null ? email : base.email(),
        password != null ? password : base.password());
  }

  public static Shipping shipping() {
    return new Shipping(
        FAKER.name().fullName(),
        FAKER.address().streetAddress(),
        FAKER.address().city(),
        FAKER.regexify("[1-9][0-9]{4}"));
  }
}
