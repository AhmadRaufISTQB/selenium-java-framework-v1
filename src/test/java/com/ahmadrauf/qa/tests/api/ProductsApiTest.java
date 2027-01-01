package com.ahmadrauf.qa.tests.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.ahmadrauf.qa.api.models.ErrorResponse;
import com.ahmadrauf.qa.api.models.Product;
import com.ahmadrauf.qa.api.models.ProductList;
import com.ahmadrauf.qa.data.Catalog;
import com.ahmadrauf.qa.tests.base.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

@Epic("API")
@Feature("Catalog")
@Owner("Ahmad Rauf")
public class ProductsApiTest extends BaseApiTest {

  @Test(groups = {"smoke", "regression", "api"}, description = "Lists the catalog without signing in")
  public void listsCatalog() {
    ProductList list = api().products(Map.of());
    assertThat(list.total()).isPositive().isEqualTo(list.items().size());
    assertThat(list.items()).allSatisfy(p -> {
      assertThat(p.price()).isPositive();
      assertThat(p.category()).isIn("home", "kitchen", "outdoor");
    });
  }

  @Test(groups = {"regression", "api"}, description = "Filters by search and category, and sorts by price")
  public void filtersAndSorts() {
    assertThat(api().products(Map.of("q", "LAMP")).items())
        .isNotEmpty()
        .allSatisfy(p -> assertThat(p.name().toLowerCase()).contains("lamp"));

    assertThat(api().products(Map.of("category", "kitchen")).items())
        .isNotEmpty()
        .extracting(Product::category)
        .containsOnly("kitchen");

    List<Integer> asc = api().products(Map.of("sort", "price-asc")).items().stream().map(Product::price).toList();
    assertThat(asc).isSorted();
    List<Integer> desc = api().products(Map.of("sort", "price-desc")).items().stream().map(Product::price).toList();
    assertThat(desc).isSortedAccordingTo(Comparator.reverseOrder());
  }

  @Test(groups = {"regression", "api"}, description = "Gets one product and returns 404 for an unknown id")
  public void getsProductOr404() {
    Product lamp = api().getProduct(Catalog.DESK_LAMP).as(Product.class);
    assertThat(lamp.name()).isEqualTo("Oak Desk Lamp");
    assertThat(lamp.price()).isEqualTo(4999);

    var missing = api().getProduct("p-does-not-exist");
    assertThat(missing.statusCode()).isEqualTo(404);
    assertThat(missing.as(ErrorResponse.class).error()).isEqualTo("Product not found");
  }
}
