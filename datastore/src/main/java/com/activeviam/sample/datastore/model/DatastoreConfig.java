/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.model;

import static com.activeviam.database.api.types.ILiteralType.DOUBLE;
import static com.activeviam.database.api.types.ILiteralType.INT;
import static com.activeviam.database.api.types.ILiteralType.LOCAL_DATE;
import static com.activeviam.database.api.types.ILiteralType.STRING;

import com.activeviam.database.datastore.api.description.IDatastoreSchemaDescription;
import com.activeviam.database.datastore.api.description.IReferenceDescription;
import com.activeviam.database.datastore.api.description.IStoreDescription;
import com.activeviam.database.datastore.api.description.impl.DatastoreSchemaDescription;
import com.activeviam.database.datastore.api.description.impl.ReferenceDescription;
import com.activeviam.database.datastore.api.description.impl.StoreDescription;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the datastore: the Trades, Books and FX rates stores, and the reference from Trades to
 * Books.
 */
@Configuration
@RequiredArgsConstructor
public class DatastoreConfig {

  private IStoreDescription createTradesStoreDescription() {
    /* {@codeBlock: MinimalDatastoreServer.tradesStore} */
    return StoreDescription.builder()
        .withStoreName(ModelConstants.TRADES_STORE_NAME)
        .withField(ModelConstants.TRADES_AS_OF_DATE, LOCAL_DATE)
        .asKeyField()
        .withField(ModelConstants.TRADES_TRADE_ID, STRING)
        .asKeyField()
        .withField(ModelConstants.TRADES_BOOK_ID, INT)
        .withField(ModelConstants.TRADES_RISK_CLASS, STRING)
        .withField(ModelConstants.TRADES_RISK_FACTOR, STRING)
        .asKeyField()
        .withField(ModelConstants.TRADES_SENSITIVITY, STRING)
        .asKeyField()
        .withField(ModelConstants.TRADES_CURRENCY, STRING)
        .withField(ModelConstants.TRADES_PNL, DOUBLE)
        .build();
    /* {@codeBlock: MinimalDatastoreServer.tradesStore} */
  }

  private IStoreDescription createBooksStoreDescription() {
    /* {@codeBlock: MinimalDatastoreServer.booksStore} */
    return StoreDescription.builder()
        .withStoreName(ModelConstants.BOOKS_STORE_NAME)
        .withField(ModelConstants.BOOKS_BOOK_ID, INT)
        .asKeyField()
        .withField(ModelConstants.BOOKS_BOOK, STRING)
        .withField(ModelConstants.BOOKS_TRADING_DESK, STRING)
        .withField(ModelConstants.BOOKS_SUB_BUSINESS_UNIT, STRING)
        .withField(ModelConstants.BOOKS_BUSINESS_UNIT, STRING)
        .build();
    /* {@codeBlock: MinimalDatastoreServer.booksStore} */
  }

  /**
   * The FX rates store is isolated: no reference links it to the Trades store. Its rates are
   * brought into the cube by a lookup measure (see {@link PivotManagerConfig}).
   */
  private IStoreDescription createFxRatesStoreDescription() {
    /* {@codeBlock: MinimalDatastoreServer.fxRatesStore} */
    return StoreDescription.builder()
        .withStoreName(ModelConstants.FX_RATES_STORE_NAME)
        .withField(ModelConstants.FX_RATES_AS_OF_DATE, LOCAL_DATE)
        .asKeyField()
        .withField(ModelConstants.FX_RATES_CURRENCY, STRING)
        .asKeyField()
        .withField(ModelConstants.FX_RATES_RATE_TO_EUR, DOUBLE)
        .build();
    /* {@codeBlock: MinimalDatastoreServer.fxRatesStore} */
  }

  private Collection<IReferenceDescription> references() {
    final Collection<IReferenceDescription> references = new LinkedList<>();
    /* {@codeBlock: MinimalDatastoreServer.tradesToBooksReference} */
    references.add(
        ReferenceDescription.builder()
            .fromStore(ModelConstants.TRADES_STORE_NAME)
            .toStore(ModelConstants.BOOKS_STORE_NAME)
            .withName(ModelConstants.TRADES_TO_BOOKS_REF)
            .withMapping(ModelConstants.TRADES_BOOK_ID, ModelConstants.BOOKS_BOOK_ID)
            .build());
    /* {@codeBlock: MinimalDatastoreServer.tradesToBooksReference} */
    return references;
  }

  @Bean
  public IDatastoreSchemaDescription datastoreSchemaDescription() {
    final List<IStoreDescription> stores = new LinkedList<>();
    stores.add(createTradesStoreDescription());
    stores.add(createBooksStoreDescription());
    stores.add(createFxRatesStoreDescription());

    return new DatastoreSchemaDescription(stores, references());
  }
}
