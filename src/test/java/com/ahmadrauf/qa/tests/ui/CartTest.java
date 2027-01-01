package com.ahmadrauf.qa.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.data.Catalog;
import com.ahmadrauf.qa.pages.CartPage;
import com.ahmadrauf.qa.tests.base.BaseUiTest;
import com.ahmadrauf.qa.utils.Money;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.testng.annotations.Test;

@Epic("Storefront")
@Feature("Cart")
@Owner("Ahmad Rauf")
public class CartTest extends BaseUiTest {

  /** Seeds the cart through the API: faster and more reliable than clicking through the catalog. */
  private CartPage openSeededCart() {
    userApi().addToCart(Catalog.DESK_LAMP, 1).then().statusCode(200);
    userApi().addToCart(Catalog.WATER_BOTTLE, 2).then().statusCode(200);
    return cartPage().open().waitForLines(2);
  }

  @Test(groups = {"regression", "ui"}, description = "Changes a quantity and recalculates the totals")
  public void changesQuantity() {
    CartPage cart = openSeededCart();
    assertThat(cart.subtotal()).isEqualTo(Money.format(4999 + 2499 * 2));

    cart.setQuantity("Oak Desk Lamp", 3).waitForSubtotal(Money.format(4999 * 3 + 2499 * 2));
    assertThat(cart.lineTotal("Oak Desk Lamp")).isEqualTo(Money.format(4999 * 3));
    assertThat(cart.header.waitForCartCount(5)).isEqualTo(5);
  }

  @Test(groups = {"regression", "ui"}, description = "Removes every line and shows the empty cart")
  public void removesAllLines() {
    CartPage cart = openSeededCart();

    cart.remove("Oak Desk Lamp").waitForLines(1);
    cart.remove("Insulated Water Bottle").waitForLines(0);

    assertThat(cart.isEmptyStateShown()).isTrue();
    assertThat(cart.isCheckoutShown()).isFalse();
    assertThat(cart.header.waitForCartCount(0)).isZero();
    assertThat(userApi().cart().items()).isEmpty();
  }
}
