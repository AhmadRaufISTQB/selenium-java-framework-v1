package com.ahmadrauf.qa.tests.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.CartLine;
import com.ahmadrauf.qa.api.models.Product;
import com.ahmadrauf.qa.pages.ProductsPage;
import com.ahmadrauf.qa.tests.base.BaseUiTest;
import com.ahmadrauf.qa.utils.Money;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

@Epic("Storefront")
@Feature("Catalog")
@Owner("Ahmad Rauf")
public class CatalogTest extends BaseUiTest {

  @Test(groups = {"smoke", "regression", "ui"}, description = "Searches the catalog and shows an empty state")
  public void searchesCatalog() {
    ProductsPage products = productsPage().open();

    products.searchFor("skillet").waitForResults(1);
    assertThat(products.names()).containsExactly("Cast Iron Skillet");

    products.searchFor("no-such-thing").waitForResults(0);
    assertThat(products.isEmptyStateShown()).isTrue();
  }

  @Test(groups = {"regression", "ui"}, description = "Filters by category and sorts by price")
  public void filtersAndSorts() {
    List<String> outdoor =
        api().products(Map.of("category", "outdoor")).items().stream().map(Product::name).toList();
    int all = api().products(Map.of()).total();

    ProductsPage products = productsPage().open().filterBy("outdoor");
    products.waitForNames(outdoor);
    assertThat(products.categories()).containsOnly("outdoor");

    products.filterBy("").sortBy("price-asc").waitForResults(all);
    List<Integer> prices = products.prices().stream().map(Money::parse).toList();
    assertThat(prices).isSorted();
  }

  @Test(groups = {"smoke", "regression", "ui"}, description = "Adds products to the cart and updates the badge")
  public void addsToCart() {
    ProductsPage products = productsPage().open();

    products.addToCart("Oak Desk Lamp");
    products.header.waitForCartCount(1);
    assertThat(products.toast()).isEqualTo("Oak Desk Lamp added to cart");

    products.addToCart("Wool Hiking Socks");
    products.header.waitForCartCount(2);

    // The screen and the back end agree.
    assertThat(userApi().cart().items())
        .extracting(CartLine::name)
        .containsExactlyInAnyOrder("Oak Desk Lamp", "Wool Hiking Socks");
  }
}
