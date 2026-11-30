/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.loading;

import com.activeviam.database.api.DatabasePrinter;
import com.activeviam.database.datastore.api.IDatastore;
import com.activeviam.sample.datastore.model.ModelConstants;
import com.activeviam.source.common.api.IMessageChannel;
import com.activeviam.source.csv.api.CsvMessageChannelFactory;
import com.activeviam.source.csv.api.ICsvSource;
import com.activeviam.source.csv.api.IFileInfo;
import com.activeviam.source.csv.api.ILineReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Loads the CSV files into the datastore in a single transaction. */
@Slf4j
@RequiredArgsConstructor
public class LoadingService {
  private final IDatastore database;
  private final ICsvSource<Path> source;
  private final CsvMessageChannelFactory<Path> channelFactory;

  public void initialLoad() {
    log.info("Initial data load started.");
    final Collection<IMessageChannel<IFileInfo<Path>, ILineReader>> csvChannels = new ArrayList<>();
    csvChannels.add(
        channelFactory.createChannel(SourceConfig.TRADES_TOPIC, ModelConstants.TRADES_STORE_NAME));
    csvChannels.add(
        channelFactory.createChannel(SourceConfig.BOOKS_TOPIC, ModelConstants.BOOKS_STORE_NAME));
    csvChannels.add(
        channelFactory.createChannel(
            SourceConfig.FX_RATES_TOPIC, ModelConstants.FX_RATES_STORE_NAME));

    final var before = System.nanoTime();

    database.edit(t -> {
      source.fetch(csvChannels);
      t.forceCommit();
    });

    final var elapsed = System.nanoTime() - before;
    log.info("Initial data load completed in {} ms.", TimeUnit.NANOSECONDS.toMillis(elapsed));

    DatabasePrinter.printTableSizes(database.getMasterHead());
  }
}
