/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore.model;

/** Names of the stores, references and fields of the datastore. */
public final class ModelConstants {

  // Store names
  public static final String TRADES_STORE_NAME = "Trades";
  public static final String BOOKS_STORE_NAME = "Books";
  public static final String FX_RATES_STORE_NAME = "FxRates";

  // Reference names
  public static final String TRADES_TO_BOOKS_REF = "TradesToBooks";

  // Trades fields
  public static final String TRADES_AS_OF_DATE = "AsOfDate";
  public static final String TRADES_TRADE_ID = "TradeId";
  public static final String TRADES_BOOK_ID = "BookId";
  public static final String TRADES_RISK_CLASS = "RiskClass";
  public static final String TRADES_RISK_FACTOR = "RiskFactor";
  public static final String TRADES_SENSITIVITY = "Sensitivity";
  public static final String TRADES_CURRENCY = "Currency";
  public static final String TRADES_PNL = "PnL";

  // Books fields
  public static final String BOOKS_BOOK_ID = "BookId";
  public static final String BOOKS_BOOK = "Book";
  public static final String BOOKS_TRADING_DESK = "TradingDesk";
  public static final String BOOKS_SUB_BUSINESS_UNIT = "SubBusinessUnit";
  public static final String BOOKS_BUSINESS_UNIT = "BusinessUnit";

  // FX rates fields
  public static final String FX_RATES_AS_OF_DATE = "AsOfDate";
  public static final String FX_RATES_CURRENCY = "Currency";
  public static final String FX_RATES_RATE_TO_EUR = "RateToEUR";

  private ModelConstants() {}
}
