# Selenium Java Framework

UI and API test automation for a web store with **Selenium 4**, **Java 21**, **TestNG**, **REST Assured** and
**Allure**. It shows how I build a Selenium framework for a team: thread-safe parallel browsers, explicit waits
only, page objects, API-driven test data, Selenium Grid support and a CI pipeline that publishes an Allure
report with history.

[![CI](https://github.com/AhmadRaufISTQB/selenium-java-framework-v1/actions/workflows/ci.yml/badge.svg)](https://github.com/AhmadRaufISTQB/selenium-java-framework-v1/actions/workflows/ci.yml)
[![Allure report](https://img.shields.io/badge/report-Allure-4fb845)](https://ahmadraufistqb.github.io/selenium-java-framework-v1/)

## Coverage

| Suite | Tests | What it proves |
| --- | --- | --- |
| API (REST Assured) | 15 | Auth, catalog, cart and orders: validation, limits, totals, access control and data isolation |
| UI (Selenium) | 12 | Sign-in and its errors, redirect after sign-in, search, filters, sorting, cart, checkout validation |
| End to end | 1 | Search → cart → checkout → confirmation → history, verified against the back end |

The tests run against **Lumen Market**, a small store in [`demo-app/`](demo-app) that starts in a second,
so the suite never depends on an external site.

## Quick start

Requires Java 21, Maven 3.9+, Node 20+ and Chrome.

```bash
TEST_HOOKS=1 node demo-app/server.js &   # start the store on port 3100
mvn test                                  # full regression, headless Chrome, 4 parallel threads
mvn test -Dsuite=smoke                    # critical paths only
mvn test -Dsuite=api                      # API only
mvn test -Dbrowser=firefox -Dheadless=false
npx allure@3 generate target/allure-results && npx allure@3 open   # view the report
```

Any setting can be overridden with `-Dkey=value` or an environment variable (`BASE_URL`, `BROWSER`, ...).
Profiles live in [`src/test/resources/config`](src/test/resources/config) and are picked with `-Denv=staging`.

### Selenium Grid

```bash
docker compose up -d                      # Grid hub, Chrome and Firefox nodes, and the store
mvn test -Dgrid.url=http://localhost:4444 -Dbase.url=http://app:3100 -Dapi.url=http://localhost:3100
```

## Architecture

```mermaid
flowchart LR
  subgraph Tests[src/test]
    API[api tests]
    UI[ui tests]
    E2E[e2e tests]
    BASE[BaseApiTest → BaseUiTest]
    L[listeners<br/>retry · failure evidence]
  end
  subgraph Framework[src/main]
    CFG[Config]
    DRV[DriverFactory + DriverManager<br/>ThreadLocal]
    PO[page objects + Header]
    CL[StoreApiClient<br/>REST Assured]
    TD[TestData · Money]
  end
  API --> BASE
  UI --> BASE
  E2E --> BASE
  BASE --> DRV
  BASE --> CL
  UI --> PO
  PO --> DRV
  DRV --> APP[(Lumen Market)]
  CL --> APP
  CFG --> DRV
  CFG --> CL
```

```
src/main/java/com/ahmadrauf/qa/
  config/       Config (properties, -D and env overrides), Browser
  driver/       DriverFactory (local or Grid), DriverManager (one browser per thread)
  pages/        BasePage with explicit waits, page objects, Header component
  api/          StoreApiClient (REST Assured + Allure filter) and record models
  data/         TestData (Datafaker), Catalog
  reporting/    failure evidence for Allure
  utils/        Money: independent price and total calculations
src/test/java/com/ahmadrauf/qa/tests/
  base/         BaseApiTest, BaseUiTest, @NoSession
  listeners/    RetryAnalyzer + RetryTransformer, FailureEvidenceListener
  api/  ui/  e2e/
src/test/resources/
  config/       local and staging profiles
  suites/       regression, smoke, api and ui TestNG suites
```

## Design decisions

- **One browser per thread.** `DriverManager` keeps each WebDriver in a `ThreadLocal`, and per-test state in
  the base classes is thread-local too, so TestNG runs methods in parallel safely.
- **Explicit waits only.** Implicit waits are set to zero; every interaction waits for the element to be ready
  through `WebDriverWait`. No `Thread.sleep` anywhere.
- **Page objects wait, tests assert.** Pages expose actions and "wait for state" methods; all assertions are
  AssertJ calls in the tests.
- **Stable locators.** Elements are found by `data-testid`. XPath is used only to find a card or line by its
  visible name.
- **A new account for every test.** Each test registers its own user through the API, so tests never share a
  cart or order history.
- **UI tests skip the login form.** `BaseUiTest` signs in through the API and writes the session into the
  browser's local storage. Only tests marked `@NoSession` use the sign-in form.
- **Seed through the API, act in the UI, verify through the API.** Cart and checkout tests set data up with
  REST Assured, then confirm the back end matches the screen.
- **Independent oracle for money.** `Money.expectedTotals()` recalculates tax and shipping.
- **Retries that stay visible.** A global retry analyzer retries once in CI (0 locally); Allure still shows the
  retry, so flakiness is reported, not hidden.
- **Evidence on failure.** A listener attaches a screenshot, the URL and the page source the moment a test
  fails, before the browser closes. REST Assured calls are attached to every test.
- **Drivers are managed by Selenium Manager.** No driver binaries or WebDriverManager in the repo.

## Reporting

Allure groups tests by epic, feature and story with severity and owner. Each page action and API call is a
step; failures carry screenshots and page source. CI merges results from every job, keeps history between runs
and publishes the latest report from `main` to
[GitHub Pages](https://ahmadraufistqb.github.io/selenium-java-framework-v1/).

## CI pipeline

[`.github/workflows/ci.yml`](.github/workflows/ci.yml): compile, then API and UI suites in parallel, then one
merged Allure report. A nightly run adds Firefox. Any suite and browser can be started from the Actions tab.
Dependabot keeps Selenium, Allure and the Actions up to date.

## Tech

Selenium 4 · Java 21 · TestNG · REST Assured · AssertJ · Allure Report · Datafaker · Jackson · Log4j2 ·
Maven · Selenium Grid (Docker Compose) · GitHub Actions · GitHub Pages

---

Built by [Ahmad Rauf](https://www.linkedin.com/in/ahmad-sdet), Senior SDET · ISTQB CTFL (ASTQB)
