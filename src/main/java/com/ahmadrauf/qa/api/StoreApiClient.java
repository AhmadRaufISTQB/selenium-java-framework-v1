package com.ahmadrauf.qa.api;

import static io.restassured.RestAssured.given;

import com.ahmadrauf.qa.api.models.Cart;
import com.ahmadrauf.qa.api.models.LoginResponse;
import com.ahmadrauf.qa.api.models.NewUser;
import com.ahmadrauf.qa.api.models.Order;
import com.ahmadrauf.qa.api.models.OrderList;
import com.ahmadrauf.qa.api.models.ProductList;
import com.ahmadrauf.qa.api.models.Shipping;
import com.ahmadrauf.qa.config.Config;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * REST Assured client for the store API. Every request and response is attached to the
 * Allure report, and each method is an Allure step.
 */
public class StoreApiClient {

  private String token;

  private RequestSpecification spec() {
    RequestSpecBuilder builder =
        new RequestSpecBuilder()
            .setBaseUri(Config.apiUrl())
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured());
    if (token != null) builder.addHeader("Authorization", "Bearer " + token);
    return builder.build();
  }

  public String token() {
    return token;
  }

  // ---------- auth ----------

  @Step("Register {user.email}")
  public Response register(NewUser user) {
    return given(spec()).body(user).post("/api/auth/register");
  }

  @Step("Sign in as {email}")
  public Response login(String email, String password) {
    Response res = given(spec()).body(Map.of("email", email, "password", password)).post("/api/auth/login");
    if (res.statusCode() == 200) token = res.as(LoginResponse.class).token();
    return res;
  }

  /** Registers the user and signs in; fails fast if either call does not succeed. */
  public StoreApiClient signUpAndLogIn(NewUser user) {
    register(user).then().statusCode(201);
    login(user.email(), user.password()).then().statusCode(200);
    return this;
  }

  // ---------- catalog ----------

  @Step("List products {query}")
  public Response listProducts(Map<String, String> query) {
    return given(spec()).queryParams(query).get("/api/products");
  }

  public ProductList products(Map<String, String> query) {
    return listProducts(query).then().statusCode(200).extract().as(ProductList.class);
  }

  @Step("Get product {id}")
  public Response getProduct(String id) {
    return given(spec()).get("/api/products/{id}", id);
  }

  // ---------- cart ----------

  @Step("Get the cart")
  public Response getCart() {
    return given(spec()).get("/api/cart");
  }

  public Cart cart() {
    return getCart().then().statusCode(200).extract().as(Cart.class);
  }

  @Step("Add {quantity} x {productId} to the cart")
  public Response addToCart(String productId, Object quantity) {
    return given(spec()).body(Map.of("productId", productId, "quantity", quantity)).post("/api/cart/items");
  }

  @Step("Set {productId} quantity to {quantity}")
  public Response updateCartItem(String productId, int quantity) {
    return given(spec()).body(Map.of("quantity", quantity)).put("/api/cart/items/{id}", productId);
  }

  @Step("Remove {productId} from the cart")
  public Response removeCartItem(String productId) {
    return given(spec()).delete("/api/cart/items/{id}", productId);
  }

  // ---------- orders ----------

  @Step("Place an order")
  public Response placeOrder(Shipping shipping) {
    return given(spec()).body(Map.of("shipping", shipping)).post("/api/orders");
  }

  @Step("List orders")
  public Response listOrders() {
    return given(spec()).get("/api/orders");
  }

  public OrderList orders() {
    return listOrders().then().statusCode(200).extract().as(OrderList.class);
  }

  @Step("Get order {id}")
  public Response getOrder(String id) {
    return given(spec()).get("/api/orders/{id}", id);
  }

  public Order order(String id) {
    return getOrder(id).then().statusCode(200).extract().as(Order.class);
  }
}
