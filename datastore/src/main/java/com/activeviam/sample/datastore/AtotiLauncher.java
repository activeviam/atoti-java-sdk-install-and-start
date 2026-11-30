/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore;

import com.activeviam.activepivot.core.intf.api.cube.IActivePivotManager;
import com.activeviam.sample.datastore.loading.LoadingService;
import com.activeviam.sample.datastore.loading.SourceConfig;
import com.activeviam.sample.datastore.model.ApplicationConfig;
import com.activeviam.sample.datastore.model.DatastoreConfig;
import com.activeviam.sample.datastore.model.PivotManagerConfig;
import com.activeviam.tech.core.api.agent.AgentException;
import com.activeviam.tech.core.api.registry.Registry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * Entry point of the sample. It starts an Atoti server on top of an in-memory datastore, then loads
 * the CSV data once the application is ready.
 */
@EnableWebMvc
@EnableAutoConfiguration
@Configuration
@Import({
  DatastoreConfig.class,
  SourceConfig.class,
  PivotManagerConfig.class,
  ApplicationConfig.class,
  SecurityConfig.class,
})
@RequiredArgsConstructor
public class AtotiLauncher {
  private final IActivePivotManager manager;
  private final LoadingService loadingService;

  public static void main(final String[] args) {
    SpringApplication.run(AtotiLauncher.class, args);
  }

  @EventListener(value = ApplicationStartingEvent.class)
  public void onApplicationEvent(final ApplicationStartingEvent ignored) {
    Registry.initialize(Registry.RegistryContributions.builder().build());
  }

  @EventListener(value = ApplicationReadyEvent.class)
  public void onApplicationReady() throws AgentException {
    manager.init(null);
    manager.start();
    loadingService.initialLoad();
  }
}
