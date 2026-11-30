/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.activeviam.activepivot.server.intf.api.rest.ActivePivotRestServices;
import com.activeviam.sample.datastore.model.PivotManagerConfig;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Starts the sample application, runs an MDX query through the REST API, and checks the result
 * against the data in the CSV files.
 */
@SpringBootTest(classes = AtotiLauncher.class, webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TestAtotiLauncher {

  private static final String MDX_QUERY_URL =
      ActivePivotRestServices.REST_API_URL_PREFIX + "/cube/query/mdx";

  /** The number of lines in {@code trades.csv}, without the header. */
  private static final long EXPECTED_TRADE_COUNT = 2200;

  /** The sum of the P&L of all the trades, each converted to EUR with the rate of its date. */
  private static final double EXPECTED_PNL_EUR = 6_017_715.28;

  @Autowired private RestTestClient restTestClient;

  @Test
  void testMdxQueryReturnsTheLoadedData() {
    final String mdx =
        "SELECT {[Measures].[contributors.COUNT], [Measures].["
            + PivotManagerConfig.MEASURE_PNL_EUR
            + "]} ON COLUMNS FROM ["
            + PivotManagerConfig.CUBE_NAME
            + "]";

    final String response =
        this.restTestClient
            .post()
            .uri(MDX_QUERY_URL)
            .headers(headers ->
                headers.setBasicAuth(SecurityConfig.USER_ADMIN, SecurityConfig.USER_ADMIN))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .body("{\"mdx\": \"" + mdx + "\"}")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(String.class)
            .returnResult()
            .getResponseBody();

    final DocumentContext cellSet = JsonPath.parse(response);
    final List<Number> tradeCount = cellSet.read("$.cells[?(@.ordinal == 0)].value");
    final List<Number> pnlEur = cellSet.read("$.cells[?(@.ordinal == 1)].value");
    assertThat(tradeCount.getFirst().longValue())
        .as("Number of trades")
        .isEqualTo(EXPECTED_TRADE_COUNT);
    assertThat(pnlEur.getFirst().doubleValue())
        .as("P&L in EUR")
        .isCloseTo(EXPECTED_PNL_EUR, within(0.01));
  }
}
