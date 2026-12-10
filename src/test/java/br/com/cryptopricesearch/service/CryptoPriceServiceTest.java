package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;

import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRangeRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.price.GetPriceResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.model.Interval;
import br.com.cryptopricesearch.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CryptoPriceServiceTest {

    @Mock
    private CoinGeckoClient coinGeckoClient;

    @InjectMocks
    private CryptoPriceService cryptoPriceService;

    @Test
    void returnsPriceUsingNormalizedCurrency() {
        when(coinGeckoClient.getPrice("bitcoin", "usd")).thenReturn(new BigDecimal("65000.50"));

        GetPriceResponse response = cryptoPriceService.getPrice("bitcoin", "USD");

        assertEquals("bitcoin", response.coinId());
        assertEquals("usd", response.currency());
        assertEquals(new BigDecimal("65000.50"), response.price());
    }

    @Test
    void returnsMarketCoinsUsingNormalizedCurrency() {
        Pageable pageable = PageRequest.of(0,10);

        Slice<GetCoinResponse> expectedResponse =
                new SliceImpl<>(List.of(),pageable,false);

        when(coinGeckoClient.getMarketCoins(
                "usd",
                Order.MARKET_CAP_DESC,
                pageable
        )).thenReturn(expectedResponse);

        Slice<GetCoinResponse> response =
                cryptoPriceService.getMarketCoins(
                        "USD",
                        Order.MARKET_CAP_DESC,
                        pageable
                );

        assertEquals(expectedResponse, response);

        verify(coinGeckoClient).getMarketCoins(
                "usd",
                Order.MARKET_CAP_DESC,
                pageable
        );
    }

    @Test
    void returnsSearchResultsUsingNormalizedQuery() {
        SearchResponse expectedResponse =
                new SearchResponse(List.of());

        when(coinGeckoClient.search("bitcoin"))
                .thenReturn(expectedResponse);

        SearchResponse response =
                cryptoPriceService.search("BITCOIN");

        assertEquals(expectedResponse, response);

        verify(coinGeckoClient).search("bitcoin");
    }

    @Test
    void returnsCoinDetailsFromClient() {
        CoinDetailsResponse expectedResponse =
                new CoinDetailsResponse("bitcoin", "btc", "Bitcoin", 1, null);

        when(coinGeckoClient.getCoinDetails("bitcoin")).thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getCoinDetails("bitcoin"));
    }

    @Test
    void returnsMarketChartUsingNormalizedCurrencyAndPrecisionAsText() {
        MarketChartResponse expectedResponse = new MarketChartResponse(List.of(), List.of(), List.of());
        MarketChartRequest request = new MarketChartRequest("USD", 30, Interval.DAILY, 2);

        when(coinGeckoClient.getMarketChart("bitcoin", "usd", 30, Interval.DAILY, "2"))
                .thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getMarketChart("bitcoin", request));
    }

    @Test
    void passesNullPrecisionWhenMarketChartPrecisionIsAbsent() {
        MarketChartResponse expectedResponse = new MarketChartResponse(List.of(), List.of(), List.of());
        MarketChartRequest request = new MarketChartRequest("usd", 7, null, null);

        when(coinGeckoClient.getMarketChart("bitcoin", "usd", 7, null, null))
                .thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getMarketChart("bitcoin", request));
    }

    @Test
    void returnsMarketChartRangeUsingNormalizedCurrencyAndPrecisionAsText() {
        MarketChartResponse expectedResponse = new MarketChartResponse(List.of(), List.of(), List.of());
        MarketChartRangeRequest request =
                new MarketChartRangeRequest("BRL", 1700000000L, 1700086400L, Interval.HOURLY, 4);

        when(coinGeckoClient.getMarketChartRange(
                "bitcoin", "brl", 1700000000L, 1700086400L, Interval.HOURLY, "4"))
                .thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getMarketChartRange("bitcoin", request));
    }

    @Test
    void returnsTrendingFromClient() {
        TrendingResponse expectedResponse = new TrendingResponse(List.of());
        when(coinGeckoClient.getTrending()).thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getTrending());
    }

    @Test
    void returnsGlobalMarketFromClient() {
        GlobalMarketResponse expectedResponse = new GlobalMarketResponse(
                17397, 1476, Map.of(), Map.of(), Map.of(), null, null, 1779878351L, null);
        when(coinGeckoClient.getGlobalMarket()).thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getGlobalMarket());
    }

    @Test
    void returnsExchangeRatesFromClient() {
        ExchangeRatesResponse expectedResponse = new ExchangeRatesResponse(Map.of());
        when(coinGeckoClient.getExchangeRates()).thenReturn(expectedResponse);

        assertSame(expectedResponse, cryptoPriceService.getExchangeRates());
    }
}
