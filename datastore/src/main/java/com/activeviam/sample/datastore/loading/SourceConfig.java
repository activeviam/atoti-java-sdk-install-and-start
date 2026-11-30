/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.loading;

import com.activeviam.database.datastore.api.IDatastore;
import com.activeviam.sample.datastore.model.ModelConstants;
import com.activeviam.source.csv.api.CsvMessageChannelFactory;
import com.activeviam.source.csv.api.CsvParserConfiguration;
import com.activeviam.source.csv.api.CsvParserConfiguration.CsvParserConfigurationBuilder;
import com.activeviam.source.csv.api.CsvSourceConfiguration;
import com.activeviam.source.csv.api.FileSystemCsvTopicFactory;
import com.activeviam.source.csv.api.ICsvSource;
import com.activeviam.source.csv.api.ICsvTopic;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the CSV source that reads the Trades, Books and FX rates files packaged with the
 * application.
 */
@Configuration
@RequiredArgsConstructor
public class SourceConfig {

  public static final String TRADES_TOPIC = "Trades";
  public static final String BOOKS_TOPIC = "Books";
  public static final String FX_RATES_TOPIC = "FxRates";

  /* {@codeBlock: MinimalDatastoreServer.dataFiles} */
  public static final String TRADES_FILE = "data/trades.csv";
  public static final String BOOKS_FILE = "data/books.csv";
  public static final String FX_RATES_FILE = "data/fx_rates.csv";
  /* {@codeBlock: MinimalDatastoreServer.dataFiles} */

  private final IDatastore database;

  /**
   * Creates the factory for the CSV topics.
   *
   * <p>The CSV files are packaged with the application and do not change, so the topic factory does
   * not watch them for changes.
   *
   * @return the topic factory
   */
  @Bean(destroyMethod = "close")
  public FileSystemCsvTopicFactory csvTopicFactory() {
    return FileSystemCsvTopicFactory.withoutWatcherService();
  }

  /** Creates the CSV source with topics for Trades, Books and FX rates. */
  @Bean(destroyMethod = "close")
  public ICsvSource<Path> csvSource() {
    final FileSystemCsvTopicFactory csvTopicFactory = csvTopicFactory();

    final int parserThreads = Math.max(2, Runtime.getRuntime().availableProcessors() / 2);

    final CsvSourceConfiguration<Path> sourceConfiguration =
        CsvSourceConfiguration.builderForLocalFiles().parserThreads(parserThreads).build();

    final ICsvSource<Path> csvSource =
        ICsvSource.builderForLocalFiles().configuration(sourceConfiguration).build();

    csvSource.addTopic(
        createTopic(csvTopicFactory, TRADES_TOPIC, ModelConstants.TRADES_STORE_NAME, TRADES_FILE));
    csvSource.addTopic(
        createTopic(csvTopicFactory, BOOKS_TOPIC, ModelConstants.BOOKS_STORE_NAME, BOOKS_FILE));
    csvSource.addTopic(
        createTopic(
            csvTopicFactory, FX_RATES_TOPIC, ModelConstants.FX_RATES_STORE_NAME, FX_RATES_FILE));

    return csvSource;
  }

  @Bean
  public CsvMessageChannelFactory<Path> csvChannelFactory(final ICsvSource<Path> csvSource) {
    return new CsvMessageChannelFactory<>(csvSource, database);
  }

  @Bean
  public LoadingService loadingService(
      final ICsvSource<Path> source, final CsvMessageChannelFactory<Path> channelFactory) {
    return new LoadingService(database, source, channelFactory);
  }

  private ICsvTopic<Path> createTopic(
      final FileSystemCsvTopicFactory factory,
      final String topicName,
      final String storeName,
      final String filePath) {
    final List<String> columns =
        database.getTransactionManager().getSchemaDescription().getTable(storeName).getFieldNames();
    return factory.createTopic(topicName, createParserConfig(columns.size(), columns), filePath);
  }

  private CsvParserConfiguration createParserConfig(
      final int columnCount, final List<String> columns) {
    final CsvParserConfigurationBuilder builder =
        columns == null
            ? CsvParserConfiguration.builder().withColumnCount(columnCount)
            : CsvParserConfiguration.builder().withColumnNames(columns);
    builder.numberSkippedLines(1);
    return builder.build();
  }
}
