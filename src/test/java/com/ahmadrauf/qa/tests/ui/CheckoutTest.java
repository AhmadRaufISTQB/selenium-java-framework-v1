package com.ahmadrauf.qa.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.Shipping;
import com.ahmadrauf.qa.data.Catalog;
import com.ahmadrauf.qa.data.TestData;
import com.ahmadrauf.qa.pages.CheckoutPage;
import com.ahmadrauf.qa.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.testng.annotations.Test;

@Epic("Storefront")
@Feature("Checkout")
@Owner("Ahmad Rauf")
public class CheckoutTest extends BaseUiTest {

  @Test(groups = {"regression", "ui"}, description = "Shows field errors, then accepts valid details")
  public void validatesShippingDetails() {
    userApi().addToCart(Catalog.THROW_BLANKET, 1).then().statusCode(200);
    CheckoutPage checkout = checkoutPage().open();

    checkout.placeOrder(new Shipping("", "", "", "9021"));
    assertThat(checkout.waitForFieldError("fullName", "Required")).isNotBlank();
    assertThat(checkout.waitForFieldError("address", "Required")).isNotBlank();
    assertThat(checkout.waitForFieldError("city", "Required")).isNotBlank();
    assertThat(checkout.waitForFieldError("zip", "Enter a 5-digit ZIP code")).isNotBlank();
    assertThat(checkout.currentUrl()).endsWith("/checkout.html");

    checkout.placeOrder(TestData.shipping());
    checkout.waitUntil(d -> d.getCurrentUrl().matches(".*/order\\.html\\?id=ORD-\\d+$"));
  }

  @Test(groups = {"regression", "ui"}, description = "Blocks checkout when the cart is empty")
  public void blocksEmptyCart() {
    CheckoutPage checkout = checkoutPage().open();
    checkout.waitForFormError("Your cart is empty");

    checkout.placeOrder(TestData.shipping());
    assertThat(checkout.waitForFormError("Your cart is empty")).isNotBlank();
    assertThat(checkout.currentUrl()).endsWith("/checkout.html");
  }
}
