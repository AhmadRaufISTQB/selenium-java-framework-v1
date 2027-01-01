package com.ahmadrauf.qa.tests.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.StoreApiClient;
import com.ahmadrauf.qa.api.models.Cart;
import com.ahmadrauf.qa.api.models.ErrorResponse;
import com.ahmadrauf.qa.api.models.Order;
import com.ahmadrauf.qa.api.models.Shipping;
import com.ahmadrauf.qa.data.Catalog;
import com.ahmadrauf.qa.data.TestData;
import com.ahmadrauf.qa.tests.base.BaseApiTest;
import com.ahmadrauf.qa.utils.Money;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

@Epic("API")
@Feature("Cart and orders")
@Owner("Ahmad Rauf")
public class CartOrderApiTest extends BaseApiTest {

  @Test(groups = {"regression", "api", "security"}, description = "Cart and orders require a signed-in user")
  @Severity(SeverityLevel.CRITICAL)
  public void requiresSignIn() {
    for (Response res : List.of(api().getCart(), api().addToCart(Catalog.DESK_LAMP, 1), api().listOrders())) {
      assertThat(res.statusCode()).isEqualTo(401);
      assertThat(res.as(ErrorResponse.class).error()).isEqualTo("Sign in required");
    }
  }

  @Test(groups = {"smoke", "regression", "api"}, description = "Adds, updates and removes items with correct totals")
  @Story("Manage the cart")
  @Severity(SeverityLevel.CRITICAL)
  public void managesCart() {
    userApi().addToCart(Catalog.DESK_LAMP, 2);
    Cart cart = userApi().addToCart(Catalog.HIKING_SOCKS, 1).as(Cart.class);
    assertThat(cart.itemCount()).isEqualTo(3);
    assertThat(cart.subtotal()).isEqualTo(4999 * 2 + 1599);

    // Adding the same product again raises its quantity instead of adding a second line.
    cart = userApi().addToCart(Catalog.HIKING_SOCKS, 2).as(Cart.class);
    assertThat(cart.items()).hasSize(2);

    cart = userApi().updateCartItem(Catalog.DESK_LAMP, 1).as(Cart.class);
    assertThat(cart.subtotal()).isEqualTo(4999 + 1599 * 3);

    cart = userApi().removeCartItem(Catalog.DESK_LAMP).as(Cart.class);
    assertThat(cart.items()).extracting(l -> l.productId()).containsExactly(Catalog.HIKING_SOCKS);
    assertThat(userApi().cart()).isEqualTo(cart);
  }

  @Test(groups = {"regression", "api"}, description = "Enforces quantity limits and available stock")
  public void enforcesLimits() {
    SoftAssertions soft = new SoftAssertions();
    for (Object quantity : List.of(0, -1, 11, 1.5)) {
      soft.assertThat(userApi().addToCart(Catalog.DESK_LAMP, quantity).statusCode())
          .as("quantity %s", quantity)
          .isEqualTo(400);
    }
    soft.assertThat(userApi().addToCart("p-unknown", 1).statusCode()).isEqualTo(404);
    soft.assertAll();

    assertThat(userApi().addToCart(Catalog.HEADLAMP, 3).statusCode()).isEqualTo(200);
    Response over = userApi().addToCart(Catalog.HEADLAMP, 1);
    assertThat(over.statusCode()).isEqualTo(409);
    assertThat(over.as(ErrorResponse.class).error()).isEqualTo("Only 3 in stock");
  }

  @Test(groups = {"smoke", "regression", "api"}, description = "Places an order with correct totals and empties the cart")
  @Story("Place an order")
  @Severity(SeverityLevel.BLOCKER)
  public void placesOrder() {
    userApi().addToCart(Catalog.SKILLET, 1);
    userApi().addToCart(Catalog.CUTTING_BOARD, 2);
    Shipping shipping = TestData.shipping();

    Response res = userApi().placeOrder(shipping);
    assertThat(res.statusCode()).isEqualTo(201);
    Order order = res.as(Order.class);

    Money.Totals expected = Money.expectedTotals(3999 + 1899 * 2);
    assertThat(order.id()).matches("ORD-\\d+");
    assertThat(order.status()).isEqualTo("CONFIRMED");
    assertThat(order.subtotal()).isEqualTo(expected.subtotal());
    assertThat(order.shippingCost()).isEqualTo(expected.shipping());
    assertThat(order.tax()).isEqualTo(expected.tax());
    assertThat(order.total()).isEqualTo(expected.total());
    assertThat(order.shipping()).isEqualTo(shipping);

    assertThat(userApi().cart().items()).isEmpty();
    assertThat(userApi().orders().items()).extracting(Order::id).containsExactly(order.id());
  }

  @Test(groups = {"regression", "api"}, description = "Rejects an empty cart and invalid shipping details")
  public void rejectsInvalidOrders() {
    Response empty = userApi().placeOrder(TestData.shipping());
    assertThat(empty.statusCode()).isEqualTo(400);
    assertThat(empty.as(ErrorResponse.class).error()).isEqualTo("Your cart is empty");

    userApi().addToCart(Catalog.WATER_BOTTLE, 1);
    Shipping valid = TestData.shipping();
    Response bad = userApi().placeOrder(new Shipping("", valid.address(), valid.city(), "12ab"));
    assertThat(bad.statusCode()).isEqualTo(400);
    assertThat(bad.as(ErrorResponse.class).details())
        .isEqualTo(Map.of("fullName", "Required", "zip", "Enter a 5-digit ZIP code"));
    // A rejected order must leave the cart untouched.
    assertThat(userApi().cart().itemCount()).isEqualTo(1);
  }

  @Test(groups = {"regression", "api", "security"}, description = "Never exposes one user's orders to another")
  @Story("Data isolation")
  @Severity(SeverityLevel.CRITICAL)
  public void isolatesOrdersBetweenUsers() {
    userApi().addToCart(Catalog.POUR_OVER_SET, 1);
    Order order = userApi().placeOrder(TestData.shipping()).as(Order.class);

    StoreApiClient other = new StoreApiClient().signUpAndLogIn(TestData.newUser());
    assertThat(other.getOrder(order.id()).statusCode()).isEqualTo(404);
    assertThat(other.orders().items()).isEmpty();
  }
}
