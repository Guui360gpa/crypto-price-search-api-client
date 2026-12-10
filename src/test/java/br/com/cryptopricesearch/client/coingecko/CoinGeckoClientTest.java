package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.exception.CoinGeckoRateLimitException;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import br.com.cryptopricesearch.exception.InvalidCoinGeckoRequestException;
import br.com.cryptopricesearch.model.Interval;
import br.com.cryptopricesearch.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CoinGeckoClientTest {

    private MockRestServiceServer mockServer;
    private CoinGeckoClient coinGeckoClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.coingecko.com/api/v3")
                .defaultHeader("x-cg-demo-api-key", "test-api-key");

        mockServer = MockRestServiceServer.bindTo(builder).build();

        RestClient restClient = builder.build();

        coinGeckoClient = new CoinGeckoClient(restClient);
    }


    @Test
    void returnsCoinPriceSuccessfully() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "bitcoin": {
                                "usd": 65000.50
                            }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        BigDecimal price = coinGeckoClient.getPrice("bitcoin", "USD");

        assertEquals(new BigDecimal("65000.50"), price);

        mockServer.verify();
    }


    @Test
    void throwsCoinNotFoundExceptionWhenPriceIsMissing() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON
                ));

        assertThrows(
                CoinNotFoundException.class,
                () -> coinGeckoClient.getPrice("bitcoin", "USD")
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenApiFails() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.getPrice("bitcoin", "USD")
        );

        mockServer.verify();
    }


    @Test
    void returnsMarketCoinsWithNextPage() {
        Pageable pageable = PageRequest.of(0, 2);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=usd&order=market_cap_desc&per_page=2&page=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        [
                            {
                                "id": "bitcoin",
                                "symbol": "btc",
                                "name": "Bitcoin",
                                "current_price": 65000.50
                            },
                            {
                                "id": "ethereum",
                                "symbol": "eth",
                                "name": "Ethereum",
                                "current_price": 3000.00
                            }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        Slice<GetCoinResponse> response =
                coinGeckoClient.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                );

        assertEquals(2, response.getNumberOfElements());
        assertTrue(response.hasNext());

        assertEquals("bitcoin", response.getContent().get(0).id());
        assertEquals("ethereum", response.getContent().get(1).id());

        mockServer.verify();
    }


    @Test
    void returnsMarketCoinsWithoutNextPage() {
        Pageable pageable = PageRequest.of(0, 2);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=usd&order=market_cap_desc&per_page=2&page=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        [
                            {
                                "id": "bitcoin",
                                "symbol": "btc",
                                "name": "Bitcoin",
                                "current_price": 65000.50
                            }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        Slice<GetCoinResponse> response =
                coinGeckoClient.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                );

        assertEquals(1, response.getNumberOfElements());
        assertFalse(response.hasNext());

        mockServer.verify();
    }


    @Test
    void requestsMatchingCoinGeckoPageForLaterPages() {
        // Pagina 1 (base zero) com size 2 deve trazer os itens 3 e 4: page=2 e per_page=2 na CoinGecko
        Pageable pageable = PageRequest.of(1, 2);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=usd&order=market_cap_desc&per_page=2&page=2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        [
                            {
                                "id": "solana",
                                "symbol": "sol",
                                "name": "Solana",
                                "current_price": 150.00
                            },
                            {
                                "id": "ripple",
                                "symbol": "xrp",
                                "name": "XRP",
                                "current_price": 0.50
                            }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        Slice<GetCoinResponse> response =
                coinGeckoClient.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                );

        assertEquals(1, response.getNumber());
        assertEquals("solana", response.getContent().get(0).id());
        assertEquals("ripple", response.getContent().get(1).id());

        mockServer.verify();
    }


    @Test
    void returnsEmptySliceWhenApiResponseIsNull() {
        Pageable pageable = PageRequest.of(0, 10);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=usd&order=market_cap_desc&per_page=10&page=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        Slice<GetCoinResponse> response =
                coinGeckoClient.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                );

        assertNotNull(response);
        assertTrue(response.isEmpty());
        assertFalse(response.hasNext());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenMarketApiFails() {
        Pageable pageable = PageRequest.of(0, 10);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=usd&order=market_cap_desc&per_page=10&page=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                )
        );

        mockServer.verify();
    }


    @Test
    void returnsSearchResultsSuccessfully() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/search?query=bitcoin"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "coins": [
                                {
                                    "id": "bitcoin",
                                    "name": "Bitcoin",
                                    "symbol": "BTC",
                                    "market_cap_rank": 1,
                                    "thumb": "https://example.com/bitcoin-thumb.png",
                                    "large": "https://example.com/bitcoin.png"
                                },
                                {
                                    "id": "ethereum",
                                    "name": "Ethereum",
                                    "symbol": "ETH",
                                    "market_cap_rank": 2,
                                    "thumb": "https://example.com/ethereum-thumb.png",
                                    "large": "https://example.com/ethereum.png"
                                }
                            ]
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        SearchResponse response = coinGeckoClient.search("BITCOIN");

        assertNotNull(response);
        assertEquals(2, response.coins().size());

        assertEquals("bitcoin", response.coins().get(0).id());
        assertEquals("Bitcoin", response.coins().get(0).name());
        assertEquals("BTC", response.coins().get(0).symbol());

        assertEquals("ethereum", response.coins().get(1).id());

        mockServer.verify();
    }


    @Test
    void returnsEmptySearchResponseWhenApiResponseIsNull() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/search?query=bitcoin"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        SearchResponse response = coinGeckoClient.search("BITCOIN");

        assertNotNull(response);
        assertNotNull(response.coins());
        assertTrue(response.coins().isEmpty());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenSearchApiFails() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/search?query=bitcoin"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.search("BITCOIN")
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinNotFoundExceptionWhenCoinDetailsReturnNotFound() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/unknown-coin?localization=false&tickers=false"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(
                CoinNotFoundException.class,
                () -> coinGeckoClient.getCoinDetails("unknown-coin")
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinNotFoundExceptionWhenMarketChartReturnsNotFound() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/unknown-coin/market_chart?vs_currency=usd&days=7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(
                CoinNotFoundException.class,
                () -> coinGeckoClient.getMarketChart("unknown-coin", "USD", 7, null, null)
        );

        mockServer.verify();
    }


    @Test
    void throwsInvalidCoinGeckoRequestExceptionWhenApiReturnsBadRequest() {
        Pageable pageable = PageRequest.of(0, 10);

        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                                "?vs_currency=invalid&order=market_cap_desc&per_page=10&page=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThrows(
                InvalidCoinGeckoRequestException.class,
                () -> coinGeckoClient.getMarketCoins("INVALID", Order.MARKET_CAP_DESC, pageable)
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoRateLimitExceptionWhenApiReturnsTooManyRequests() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/search?query=bitcoin"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThrows(
                CoinGeckoRateLimitException.class,
                () -> coinGeckoClient.search("bitcoin")
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenApiKeyIsRejected() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.getPrice("bitcoin", "USD")
        );

        mockServer.verify();
    }


    @Test
    void returnsCoinDetailsWithPricesForAllCurrencies() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin?localization=false&tickers=false"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "id": "bitcoin",
                            "symbol": "btc",
                            "name": "Bitcoin",
                            "market_cap_rank": 1,
                            "market_data": {
                                "current_price": {
                                    "brl": 350000.10,
                                    "eur": 60000.20,
                                    "usd": 65000.50,
                                    "jpy": 9800000
                                },
                                "market_cap": {
                                    "brl": 6900000000000,
                                    "eur": 1180000000000,
                                    "usd": 1280000000000,
                                    "jpy": 193000000000000
                                },
                                "price_change_24h": 1200.75,
                                "price_change_percentage_24h": 1.88
                            }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        CoinDetailsResponse response = coinGeckoClient.getCoinDetails("bitcoin");

        assertEquals("bitcoin", response.id());
        assertEquals(1, response.marketCapRank());

        assertEquals(4, response.marketData().currentPrice().size());
        assertEquals(new BigDecimal("350000.10"), response.marketData().currentPrice().get("brl"));
        assertEquals(new BigDecimal("65000.50"), response.marketData().currentPrice().get("usd"));

        assertEquals(4, response.marketData().marketCap().size());
        assertEquals(new BigDecimal("1180000000000"), response.marketData().marketCap().get("eur"));

        assertEquals(new BigDecimal("1.88"), response.marketData().priceChangePercentage24h());

        mockServer.verify();
    }


    private static final String CHART_JSON = """
            {
                "prices": [[1700000000000, 37000.5], [1700086400000, 37500.25]],
                "market_caps": [[1700000000000, 720000000000], [1700086400000, 730000000000]],
                "total_volumes": [[1700000000000, 15000000000], [1700086400000, 16000000000]]
            }
            """;


    @Test
    void returnsMarketChartWithOptionalParameters() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin/market_chart" +
                                "?vs_currency=usd&days=30&interval=daily&precision=2"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(CHART_JSON, MediaType.APPLICATION_JSON));

        MarketChartResponse response =
                coinGeckoClient.getMarketChart("bitcoin", "USD", 30, Interval.DAILY, "2");

        assertEquals(2, response.prices().size());
        assertEquals(new BigDecimal("37000.5"), response.prices().get(0).get(1));
        assertEquals(2, response.marketCaps().size());
        assertEquals(2, response.totalVolumes().size());

        mockServer.verify();
    }


    @Test
    void omitsOptionalParametersFromMarketChartWhenNull() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin/market_chart?vs_currency=usd&days=7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(CHART_JSON, MediaType.APPLICATION_JSON));

        MarketChartResponse response =
                coinGeckoClient.getMarketChart("bitcoin", "usd", 7, null, null);

        assertEquals(2, response.prices().size());

        mockServer.verify();
    }


    @Test
    void returnsMarketChartRangeWithOptionalParameters() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin/market_chart/range" +
                                "?vs_currency=usd&from=1700000000&to=1700086400&interval=hourly&precision=4"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(CHART_JSON, MediaType.APPLICATION_JSON));

        MarketChartResponse response = coinGeckoClient.getMarketChartRange(
                "bitcoin", "USD", 1700000000L, 1700086400L, Interval.HOURLY, "4");

        assertEquals(2, response.prices().size());
        assertEquals(new BigDecimal("37500.25"), response.prices().get(1).get(1));

        mockServer.verify();
    }


    @Test
    void returnsEmptyMarketChartWhenApiResponseIsNull() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin/market_chart?vs_currency=usd&days=7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        MarketChartResponse response =
                coinGeckoClient.getMarketChart("bitcoin", "usd", 7, null, null);

        assertNotNull(response);
        assertTrue(response.prices().isEmpty());
        assertTrue(response.marketCaps().isEmpty());
        assertTrue(response.totalVolumes().isEmpty());

        mockServer.verify();
    }


    @Test
    void returnsEmptyMarketChartRangeWhenApiResponseIsNull() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin/market_chart/range" +
                                "?vs_currency=usd&from=1700000000&to=1700086400"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        MarketChartResponse response = coinGeckoClient.getMarketChartRange(
                "bitcoin", "usd", 1700000000L, 1700086400L, null, null);

        assertNotNull(response);
        assertTrue(response.prices().isEmpty());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenCoinDetailsBodyIsEmpty() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/coins/bitcoin?localization=false&tickers=false"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.getCoinDetails("bitcoin")
        );

        mockServer.verify();
    }


    @Test
    void returnsTrendingCoinsIgnoringNftsAndCategories() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/search/trending"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "coins": [
                                {
                                    "item": {
                                        "id": "bonk",
                                        "coin_id": 28600,
                                        "name": "Bonk",
                                        "symbol": "BONK",
                                        "market_cap_rank": 60,
                                        "thumb": "https://example.com/bonk-thumb.png",
                                        "small": "https://example.com/bonk-small.png",
                                        "large": "https://example.com/bonk-large.png",
                                        "slug": "bonk",
                                        "price_btc": 7.821066970851871e-11,
                                        "score": 0,
                                        "data": {
                                            "price": 0.000005938674704566297,
                                            "price_btc": "0.0000000000782",
                                            "price_change_percentage_24h": {
                                                "usd": -3.2712597351582655,
                                                "btc": -1.5
                                            },
                                            "market_cap": "$521,967,819",
                                            "total_volume": "$100,000,000",
                                            "sparkline": "https://example.com/bonk-sparkline.svg",
                                            "content": null
                                        }
                                    }
                                }
                            ],
                            "nfts": [ { "id": "some-nft", "name": "Some NFT" } ],
                            "categories": [ { "id": 1, "name": "Base Native" } ]
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        TrendingResponse response = coinGeckoClient.getTrending();

        assertEquals(1, response.coins().size());
        assertEquals("bonk", response.coins().get(0).id());
        assertEquals(60, response.coins().get(0).marketCapRank());
        assertEquals(0, response.coins().get(0).score());
        assertEquals(new BigDecimal("0.000005938674704566297"), response.coins().get(0).priceUsd());
        assertEquals(new BigDecimal("-3.2712597351582655"),
                response.coins().get(0).priceChangePercentage24h().get("usd"));

        mockServer.verify();
    }


    @Test
    void returnsEmptyTrendingWhenApiResponseIsNull() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/search/trending"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        TrendingResponse response = coinGeckoClient.getTrending();

        assertNotNull(response.coins());
        assertTrue(response.coins().isEmpty());

        mockServer.verify();
    }


    @Test
    void returnsGlobalMarketData() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/global"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "data": {
                                "active_cryptocurrencies": 17397,
                                "upcoming_icos": 0,
                                "ongoing_icos": 49,
                                "ended_icos": 3376,
                                "markets": 1476,
                                "total_market_cap": { "btc": 34600000, "usd": 2621040321355.0405 },
                                "total_volume": { "btc": 1250000, "usd": 95133256404.37308 },
                                "market_cap_percentage": { "btc": 57.9539332566265, "eth": 12.1 },
                                "market_cap_change_percentage_24h_usd": -1.6081983639177684,
                                "volume_change_percentage_24h_usd": 33.064521460740046,
                                "updated_at": 1779878351,
                                "fear_and_greed_index": { "value": 44, "sentiment": "fear" }
                            }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        GlobalMarketResponse response = coinGeckoClient.getGlobalMarket();

        assertEquals(17397, response.activeCryptocurrencies());
        assertEquals(1476, response.markets());
        assertEquals(new BigDecimal("2621040321355.0405"), response.totalMarketCap().get("usd"));
        assertEquals(new BigDecimal("95133256404.37308"), response.totalVolume().get("usd"));
        assertEquals(new BigDecimal("57.9539332566265"), response.marketCapPercentage().get("btc"));
        assertEquals(new BigDecimal("-1.6081983639177684"), response.marketCapChangePercentage24hUsd());
        assertEquals(1779878351L, response.updatedAt());
        assertEquals(44, response.fearAndGreedIndex().value());
        assertEquals("fear", response.fearAndGreedIndex().sentiment());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenGlobalDataIsMissing() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/global"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThrows(CoinGeckoUnavailableException.class, () -> coinGeckoClient.getGlobalMarket());

        mockServer.verify();
    }


    @Test
    void returnsExchangeRatesPreservingOrder() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/exchange_rates"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "rates": {
                                "btc": { "name": "Bitcoin", "unit": "BTC", "value": 1, "type": "crypto" },
                                "usd": { "name": "US Dollar", "unit": "$", "value": 75817.765, "type": "fiat" },
                                "xau": { "name": "Gold - Troy Ounce", "unit": "XAU", "value": 16.843, "type": "commodity" }
                            }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        ExchangeRatesResponse response = coinGeckoClient.getExchangeRates();

        assertEquals(List.of("btc", "usd", "xau"), List.copyOf(response.rates().keySet()));
        assertEquals("US Dollar", response.rates().get("usd").name());
        assertEquals("$", response.rates().get("usd").unit());
        assertEquals(new BigDecimal("75817.765"), response.rates().get("usd").value());
        assertEquals("commodity", response.rates().get("xau").type());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenExchangeRatesBodyIsEmpty() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/exchange_rates"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        assertThrows(CoinGeckoUnavailableException.class, () -> coinGeckoClient.getExchangeRates());

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoRateLimitExceptionWhenTrendingReturnsTooManyRequests() {
        mockServer.expect(requestTo("https://api.coingecko.com/api/v3/search/trending"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThrows(CoinGeckoRateLimitException.class, () -> coinGeckoClient.getTrending());

        mockServer.verify();
    }
}
