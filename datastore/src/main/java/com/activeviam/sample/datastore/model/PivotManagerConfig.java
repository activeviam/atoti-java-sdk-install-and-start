/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.model;

import com.activeviam.activepivot.copper.api.Copper;
import com.activeviam.activepivot.copper.api.CopperStore;
import com.activeviam.activepivot.copper.api.UnlinkedCopperStore;
import com.activeviam.activepivot.core.datastore.api.builder.StartBuilding;
import com.activeviam.activepivot.core.impl.api.contextvalues.QueriesTimeLimit;
import com.activeviam.activepivot.core.intf.api.copper.ICopperContext;
import com.activeviam.activepivot.core.intf.api.cube.metadata.LevelIdentifier;
import com.activeviam.activepivot.core.intf.api.description.IActivePivotInstanceDescription;
import com.activeviam.activepivot.core.intf.api.description.IActivePivotManagerDescription;
import com.activeviam.activepivot.core.intf.api.description.ISelectionDescription;
import com.activeviam.activepivot.core.intf.api.description.builder.ICanBuildCubeDescription;
import com.activeviam.activepivot.core.intf.api.description.builder.ICubeDescriptionBuilder;
import com.activeviam.activepivot.core.intf.api.description.builder.dimension.ICanStartBuildingDimensions;
import com.activeviam.database.datastore.api.description.IDatastoreSchemaDescription;
import com.activeviam.tech.mvcc.api.policy.IEpochManagementPolicy;
import com.activeviam.tech.mvcc.api.policy.KeepLastEpochPolicy;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Describes the cube: its hierarchies, its measures and its epoch policy. */
@RequiredArgsConstructor
@Configuration
public class PivotManagerConfig {

  public static final String CUBE_NAME = "Trades";

  private final IDatastoreSchemaDescription datastoreSchema;

  private static final String MANAGER_NAME = "Manager";
  private static final String CATALOG_NAME = "Catalog";
  private static final String SCHEMA_NAME = "Schema";

  public static final String DOUBLE_FORMATTER = "DOUBLE[#,###.##]";
  public static final String RATE_FORMATTER = "DOUBLE[#,##0.000000]";

  // Folders
  public static final String FOLDER_PNL = "P&L";
  public static final String FOLDER_FX = "FX";

  // Dimension and hierarchy names
  public static final String DIM_ORGANIZATION = "Organization";
  public static final String HIERARCHY_BOOKING = "Booking";
  public static final String DIM_RISK = "Risk";
  public static final String HIERARCHY_RISK_FACTOR = "Risk factor";

  // Level identifiers used to join the isolated FX rates store to the cube
  private static final LevelIdentifier AS_OF_DATE_LEVEL =
      LevelIdentifier.simple(ModelConstants.TRADES_AS_OF_DATE);
  private static final LevelIdentifier CURRENCY_LEVEL =
      LevelIdentifier.simple(ModelConstants.TRADES_CURRENCY);

  // Measure names
  public static final String MEASURE_PNL_SUM = "PnL.SUM";
  public static final String MEASURE_FX_RATE = "FX rate to EUR";
  public static final String MEASURE_PNL_EUR = "PnL (EUR)";

  @Bean
  public IActivePivotManagerDescription managerDescription() {
    return StartBuilding.managerDescription(MANAGER_NAME)
        .withCatalog(CATALOG_NAME)
        .containingAllCubes()
        .withSchema(SCHEMA_NAME)
        .withSelection(schemaSelection())
        .withCube(createCubeDescription())
        .build();
  }

  @Bean
  public IEpochManagementPolicy epochManagementPolicy() {
    return new KeepLastEpochPolicy();
  }

  public ISelectionDescription schemaSelection() {
    /* {@codeBlock: MinimalDatastoreServer.selection} */
    return StartBuilding.selection(datastoreSchema)
        .fromBaseStore(ModelConstants.TRADES_STORE_NAME)
        .withAllReachableFields()
        .build();
    /* {@codeBlock: MinimalDatastoreServer.selection} */
  }

  private IActivePivotInstanceDescription createCubeDescription() {
    return configureCubeBuilder(StartBuilding.cube(CUBE_NAME)).build();
  }

  private ICanBuildCubeDescription<IActivePivotInstanceDescription> configureCubeBuilder(
      final ICubeDescriptionBuilder.INamedCubeDescriptionBuilder builder) {
    return builder
        .withContributorsCount()
        .withCalculations(this::measures)
        .withDimensions(this::dimensions)
        .withSharedContextValue(QueriesTimeLimit.of(30, TimeUnit.SECONDS))
        .withSharedMdxContext()
        .aggressiveFormulaEvaluation(true)
        .end()
        .withSharedDrillthroughProperties()
        .withMaxRows(10000)
        .end();
  }

  public ICanBuildCubeDescription<IActivePivotInstanceDescription> dimensions(
      final ICanStartBuildingDimensions builder) {

    /* {@codeBlock: MinimalDatastoreServer.dimensions} */
    return builder
        .withSingleLevelDimensions(
            ModelConstants.TRADES_AS_OF_DATE,
            ModelConstants.TRADES_TRADE_ID,
            ModelConstants.TRADES_CURRENCY,
            ModelConstants.TRADES_SENSITIVITY)

        // Booking hierarchy: Business unit → Sub business unit → Trading desk → Book
        .withDimension(DIM_ORGANIZATION)
        .withHierarchy(HIERARCHY_BOOKING)
        .withLevel(ModelConstants.BOOKS_BUSINESS_UNIT)
        .withLevel(ModelConstants.BOOKS_SUB_BUSINESS_UNIT)
        .withLevel(ModelConstants.BOOKS_TRADING_DESK)
        .withLevel(ModelConstants.BOOKS_BOOK)

        // Risk hierarchy: Risk class → Risk factor
        .withDimension(DIM_RISK)
        .withHierarchy(HIERARCHY_RISK_FACTOR)
        .withLevel(ModelConstants.TRADES_RISK_CLASS)
        .withLevel(ModelConstants.TRADES_RISK_FACTOR);
    /* {@codeBlock: MinimalDatastoreServer.dimensions} */
  }

  public void measures(final ICopperContext context) {
    // Sums the P&L in the currency of each trade. The result is only meaningful for one currency at
    // a time.
    /* {@codeBlock: MinimalDatastoreServer.pnlSum} */
    Copper.sum(ModelConstants.TRADES_PNL)
        .as(MEASURE_PNL_SUM)
        .withinFolder(FOLDER_PNL)
        .withFormatter(DOUBLE_FORMATTER)
        .publish(context);
    /* {@codeBlock: MinimalDatastoreServer.pnlSum} */

    // The FX rates store is not linked to the Trades store, so this code joins it to the cube
    // directly. The AsOfDate and Currency fields of the FX rates store are matched to the
    // AsOfDate and Currency levels.
    /* {@codeBlock: MinimalDatastoreServer.fxRateLookup} */
    final CopperStore fxRates =
        Copper.store(ModelConstants.FX_RATES_STORE_NAME)
            .joinToCube(UnlinkedCopperStore.JoinType.INNER)
            .withMapping(ModelConstants.FX_RATES_AS_OF_DATE, AS_OF_DATE_LEVEL)
            .withMapping(ModelConstants.FX_RATES_CURRENCY, CURRENCY_LEVEL);

    // Looks up the rate for the AsOfDate and Currency of the queried location.
    Copper.newLookupMeasure(fxRates.field(ModelConstants.FX_RATES_RATE_TO_EUR))
        .as(MEASURE_FX_RATE)
        .withinFolder(FOLDER_FX)
        .withFormatter(RATE_FORMATTER)
        .publish(context);
    /* {@codeBlock: MinimalDatastoreServer.fxRateLookup} */

    // Converts the P&L to EUR for each AsOfDate and Currency, then sums the converted values.
    /* {@codeBlock: MinimalDatastoreServer.pnlEur} */
    Copper.sum(ModelConstants.TRADES_PNL)
        .multiply(Copper.measure(MEASURE_FX_RATE))
        .per(AS_OF_DATE_LEVEL, CURRENCY_LEVEL)
        .sum()
        .as(MEASURE_PNL_EUR)
        .withinFolder(FOLDER_PNL)
        .withFormatter(DOUBLE_FORMATTER)
        .publish(context);
    /* {@codeBlock: MinimalDatastoreServer.pnlEur} */
  }
}
