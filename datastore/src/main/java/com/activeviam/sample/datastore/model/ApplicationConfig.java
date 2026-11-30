/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.model;

import com.activeviam.activepivot.core.datastore.api.builder.ApplicationWithDatastore;
import com.activeviam.activepivot.core.datastore.api.builder.StartBuilding;
import com.activeviam.activepivot.core.intf.api.cube.IActivePivotManager;
import com.activeviam.activepivot.core.intf.api.description.IActivePivotManagerDescription;
import com.activeviam.database.datastore.api.IDatastore;
import com.activeviam.database.datastore.api.description.IDatastoreSchemaDescription;
import com.activeviam.tech.mvcc.api.policy.IEpochManagementPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the Atoti application from the datastore schema and the cube description, and exposes its
 * manager and its datastore as beans.
 */
@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {
  private final IDatastoreSchemaDescription datastoreSchemaDescription;
  private final IActivePivotManagerDescription activePivotManagerDescription;
  private final IEpochManagementPolicy epochManagementPolicy;

  @Bean
  public ApplicationWithDatastore application() {
    return StartBuilding.application()
        .withDatastore(datastoreSchemaDescription)
        .withManager(activePivotManagerDescription)
        .withEpochPolicy(epochManagementPolicy)
        .withoutBranchRestrictions()
        .build();
  }

  @Bean
  public IActivePivotManager manager(final ApplicationWithDatastore app) {
    return app.getManager();
  }

  @Bean
  public IDatastore database(final ApplicationWithDatastore app) {
    return app.getDatastore();
  }
}
