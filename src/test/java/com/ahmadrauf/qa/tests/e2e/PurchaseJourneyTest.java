package com.ahmadrauf.qa.tests.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.Order;
import com.ahmadrauf.qa.api.models.Shipping;
import com.ahmadrauf.qa.data.TestData;
import com.ahmadrauf.qa.pages.CartPage;
import com.ahmadrauf.qa.pages.CheckoutPage;
import com.ahmadrauf.qa.pages.OrderPage;
import com.ahmadrauf.qa.pages.ProductsPage;
import com.ahmadrauf.qa.tests.base.BaseUiTest;
import com.ahmadrauf.qa.utils.Money;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Storefront")
@Feature("Purchase")
@Owner("Ahmad Rauf")
public class PurchaseJourneyTest extends BaseUiTest {

  @Test(groups = {"smoke", "regression", "e2e"}, description = "A shopper buys two products and finds the order in their history")
  @Story("Buy and track an order")
  @Severity(SeverityLevel.BLOCKER)
  @Description("The revenue path end to end. Totals are checked against an independent calculation and the stored order.")
  public void buysAndTracksAnOrder() {
    int subtotal = 2899 + 3299;
    Money.Totals totals = Money.expectedTotals(subtotal);
    Shipping shipping = TestData.shipping();

    Allure.step("Find and add two products", () -> {
      ProductsPage products = productsPage().open();
      products.searchFor("pour-over").waitForResults(1).addToCart("Ceramic Pour-Over Set");
      products.header.waitForCartCount(1);
      products.searchFor("").filterBy("outdoor").waitForResults(3).addToCart("Trail Headlamp");
      products.header.waitForCartCount(2);
      products.header.openCart();
    });

    Allure.step("Review the cart", () -> {
      CartPage cart = cartPage().waitForLines(2).waitForSubtotal(Money.format(subtotal));
      cart.checkout();
    });

    Allure.step("Pay", () -> {
      CheckoutPage checkout = checkoutPage();
      checkout.waitForSubtotal(Money.format(subtotal));
      checkout.placeOrder(shipping);
    });

    OrderPage confirmation = orderPage().waitUntilLoaded();
    String orderId = confirmation.orderId();

    Allure.step("Check the confirmation", () -> {
      assertThat(confirmation.status()).isEqualTo("CONFIRMED");
      assertThat(confirmation.subtotal()).isEqualTo(Money.format(totals.subtotal()));
      assertThat(confirmation.shipping()).isEqualTo(Money.format(totals.shipping()));
      assertThat(confirmation.tax()).isEqualTo(Money.format(totals.tax()));
      assertThat(confirmation.total()).isEqualTo(Money.format(totals.total()));
    });

    Allure.step("The order is stored and listed in the history", () -> {
      Order stored = userApi().order(orderId);
      assertThat(stored.shipping()).isEqualTo(shipping);
      assertThat(stored.total()).isEqualTo(totals.total());
      assertThat(userApi().cart().items()).isEmpty();

      confirmation.header.openOrders();
      assertThat(ordersPage().waitForRows(1).rows().getFirst()).contains(orderId, Money.format(totals.total()));
    });
  }
}
