package com.ahmadrauf.qa.pages;

import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductsPage extends BasePage {

  private static final By SEARCH = testId("search-input");
  private static final By CATEGORY = testId("category-filter");
  private static final By SORT = testId("sort-select");
  private static final By CARD = testId("product-card");
  private static final By NAME = By.cssSelector("[data-testid='product-card'] [data-testid='product-name']");
  private static final By PRICE = By.cssSelector("[data-testid='product-card'] [data-testid='product-price']");
  private static final By CATEGORY_LABEL =
      By.cssSelector("[data-testid='product-card'] [data-testid='product-category']");
  private static final By RESULT_COUNT = testId("result-count");
  private static final By EMPTY = testId("empty-results");

  public ProductsPage(WebDriver driver) {
    super(driver);
  }

  @Step("Open the catalog")
  public ProductsPage open() {
    open("/products.html");
    visible(CARD);
    return this;
  }

  @Step("Search for \"{term}\"")
  public ProductsPage searchFor(String term) {
    type(SEARCH, term);
    return this;
  }

  @Step("Filter by category \"{category}\"")
  public ProductsPage filterBy(String category) {
    selectByValue(CATEGORY, category);
    return this;
  }

  @Step("Sort by \"{order}\"")
  public ProductsPage sortBy(String order) {
    selectByValue(SORT, order);
    return this;
  }

  @Step("Add \"{name}\" to the cart")
  public ProductsPage addToCart(String name) {
    click(By.xpath(
        "//article[@data-testid='product-card'][.//*[@data-testid='product-name' and normalize-space()='"
            + name + "']]//button[@data-testid='add-to-cart']"));
    return this;
  }

  /** Waits until the result count reads "{count} products". */
  public ProductsPage waitForResults(int count) {
    waitForText(RESULT_COUNT, count + " products");
    waitForCount(CARD, count);
    return this;
  }

  /** Waits until the visible product names are exactly {@code names}, in order. */
  public List<String> waitForNames(List<String> names) {
    waitUntil(d -> textsOf(NAME).equals(names));
    return names;
  }

  public List<String> names() {
    return textsOf(NAME);
  }

  public List<String> prices() {
    return textsOf(PRICE);
  }

  public List<String> categories() {
    return textsOf(CATEGORY_LABEL);
  }

  public String resultCount() {
    return textOf(RESULT_COUNT);
  }

  public boolean isEmptyStateShown() {
    return isDisplayed(EMPTY);
  }

  public int cardCount() {
    return driver.findElements(CARD).size();
  }
}
