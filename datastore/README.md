---
title: Datastore sample application
sidebarTitle: Datastore sample
---

The `atoti-minimal-datastore-server` is a minimal in-memory Atoti Server application built with the Atoti Java SDK.
It analyzes the profit and loss (P&L) of a small trading portfolio over one working week, and converts it to EUR with
daily FX rates.
The application embeds [Atoti UI](https://docs.activeviam.com/data-visualization/atoti-ui/5.2/introduction-to-atoti-ui)
for data visualization and [Atoti Admin UI](https://docs.activeviam.com/engine/admin-ui/5.2/introduction-to-admin-ui)
for administration.
The source code is publicly available in the `datastore` folder of the [atoti-java-sdk-install-and-start](https://github.com/activeviam/atoti-java-sdk-install-and-start) repository on GitHub.

## Prerequisites

The Atoti Java
SDK [development environment](https://docs.activeviam.com/engine/java-sdk/6.2/start/install_and_start) must be
configured before building this project.

## How to build and run

**Steps**

1. Build the project. Run the following command from the project root directory:

   ```bash
   mvn clean install -DskipTests
   ```

2. Run the application using the `AtotiLauncher` main class:

   ```
   com.activeviam.sample.datastore.AtotiLauncher
   ```

3. Verify that the application started. Open a browser and navigate to `http://localhost:9090/ui`. The Atoti UI login
   page appears. 

**Accessing the application**

The application exposes two interfaces on port 9090:

| Interface      | URL                              |
|----------------|----------------------------------|
| Atoti UI       | `http://localhost:9090/ui`       |
| Atoti Admin UI | `http://localhost:9090/admin/ui` |

The following credentials are available by default:

| Username | Password | Access level |
|----------|----------|--------------|
| `admin`  | `admin`  | Full access  |
| `user`   | `user`   | Read-only    |

## What the data model contains

The application defines three stores. `Trades` and `Books` are linked by a reference. `FxRates` is an isolated store:
no reference links it to the other stores, and the cube reads it through a lookup measure.

The data is a small extract of a historical value-at-risk dataset: 100 trades across 5 books, from Monday 13 to
Friday 17 October 2025. The FX rates are illustrative, not market data.

### Stores

#### `Trades` store

The `Trades` store is the fact table. It holds one P&L value per trade, risk factor, sensitivity and as-of date.

| Field         | Type         | Role                         |
|---------------|--------------|------------------------------|
| `AsOfDate`    | `LOCAL_DATE` | Key                          |
| `TradeId`     | `STRING`     | Key                          |
| `BookId`      | `INT`        | Foreign key to `Books.BookId` |
| `RiskClass`   | `STRING`     |                              |
| `RiskFactor`  | `STRING`     | Key                          |
| `Sensitivity` | `STRING`     | Key                          |
| `Currency`    | `STRING`     | Currency of the trade        |
| `PnL`         | `DOUBLE`     | P&L in the trade currency    |

#### `Books` store

The `Books` store describes the organization that each book belongs to.

| Field             | Type     | Role |
|-------------------|----------|------|
| `BookId`          | `INT`    | Key  |
| `Book`            | `STRING` |      |
| `TradingDesk`     | `STRING` |      |
| `SubBusinessUnit` | `STRING` |      |
| `BusinessUnit`    | `STRING` |      |

#### `FxRates` store

The `FxRates` store holds the rate to convert one unit of each currency to EUR, for each as-of date.

| Field       | Type         | Role |
|-------------|--------------|------|
| `AsOfDate`  | `LOCAL_DATE` | Key  |
| `Currency`  | `STRING`     | Key  |
| `RateToEUR` | `DOUBLE`     |      |

### References

| Reference name  | From field      | To field       |
|-----------------|-----------------|----------------|
| `TradesToBooks` | `Trades.BookId` | `Books.BookId` |

## What the cube contains

The cube is named `Trades`. Its selection is based on the `Trades` store with `withAllReachableFields()`, which joins the
`Books` store through the reference above. The `FxRates` store is not part of the selection.

### Dimensions

| Dimension      | Hierarchy     | Levels                                                       |
|----------------|---------------|--------------------------------------------------------------|
| (flat)         | `AsOfDate`    | `AsOfDate`                                                   |
| (flat)         | `TradeId`     | `TradeId`                                                    |
| (flat)         | `Currency`    | `Currency`                                                   |
| (flat)         | `Sensitivity` | `Sensitivity`                                                |
| `Organization` | `Booking`     | `BusinessUnit` → `SubBusinessUnit` → `TradingDesk` → `Book` |
| `Risk`         | `Risk factor` | `RiskClass` → `RiskFactor`                                   |

### Measures

| Measure          | Definition                                                                                         |
|------------------|----------------------------------------------------------------------------------------------------|
| `PnL.SUM`        | Sum of `PnL` in the trade currency. Only meaningful when the query is sliced by `Currency`.        |
| `FX rate to EUR` | Lookup of `FxRates.RateToEUR` for the `AsOfDate` and `Currency` of the query location.             |
| `PnL (EUR)`      | `PnL.SUM × FX rate to EUR`, computed per `AsOfDate` and `Currency`, then summed.                   |

## How the project is structured

### How the business model is configured

- [`DatastoreConfig`](src/main/java/com/activeviam/sample/datastore/model/DatastoreConfig.java): the stores and the reference
- [`PivotManagerConfig`](src/main/java/com/activeviam/sample/datastore/model/PivotManagerConfig.java): the cube, its dimensions and its measures
- [`ApplicationConfig`](src/main/java/com/activeviam/sample/datastore/model/ApplicationConfig.java): the application built from the two above
- [`ModelConstants`](src/main/java/com/activeviam/sample/datastore/model/ModelConstants.java): the store, field and level names

### How the loading logic is built

At startup, the application loads the CSV files in [`src/main/resources/data`](src/main/resources/data) into the
Datastore:

- [`SourceConfig`](src/main/java/com/activeviam/sample/datastore/loading/SourceConfig.java): the CSV source
- [`LoadingService`](src/main/java/com/activeviam/sample/datastore/loading/LoadingService.java): the initial load

### What the startup sequence does

The startup sequence is defined in `AtotiLauncher` and runs in two steps:

1. `ApplicationStartingEvent` — initializes the Atoti `Registry`.
2. `ApplicationReadyEvent` — starts the `IActivePivotManager`, then triggers the initial CSV load via `LoadingService`.

### How the security is defined

- [`SecurityConfig`](src/main/java/com/activeviam/sample/datastore/SecurityConfig.java): the two users
  listed in [Accessing the application](#how-to-build-and-run)

## What are the project dependencies?

The dependencies are declared in [`pom.xml`](pom.xml). For the Spring Boot version that each Atoti Java SDK version
requires, see [dependencies](https://docs.activeviam.com/engine/java-sdk/6.2/release/dependencies).

## Atoti UI

Atoti UI is available at `http://localhost:9090/ui` once the application is running.

Atoti UI is the main data visualization interface for Atoti Server. Log in with `admin` / `admin` for full access, or
`user` / `user` for read-only access.

For more information, see
the [Atoti UI user guide](https://docs.activeviam.com/data-visualization/atoti-ui/5.2/user-guide/navigate-atoti-ui/home-page).

## Atoti Admin UI

Atoti Admin UI is available at `http://localhost:9090/admin/ui` once the application is running.

Atoti Admin UI is the administration interface for Atoti Server. It provides access to metadata, datastore contents, and
system diagnostics.

For more information, see
the [Atoti Admin UI introduction](https://docs.activeviam.com/engine/admin-ui/5.2/introduction-to-admin-ui).
