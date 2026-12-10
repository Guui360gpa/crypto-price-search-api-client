package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRateResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.FearAndGreedIndexResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.details.MarketDataResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingCoinResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.model.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class CryptoPriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoinGeckoClient coinGeckoClient;

    @Test
    void returnsPriceUsingNormalizedCurrency() throws Exception {
        when(coinGeckoClient.getPrice("bitcoin", "brl")).thenReturn(new BigDecimal("350000.10"));

        mockMvc.perform(get("/crypto/prices/coin/bitcoin").param("currency", "BRL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinId").value("bitcoin"))
                .andExpect(jsonPath("$.currency").value("brl"))
                .andExpect(jsonPath("$.price").value(350000.10));
    }

    @Test
    void usesUsdAsDefaultPriceCurrency() throws Exception {
        when(coinGeckoClient.getPrice("bitcoin", "usd")).thenReturn(new BigDecimal("65000.50"));

        mockMvc.perform(get("/crypto/prices/coin/bitcoin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("usd"));
    }

    @Test
    void returnsMarketCoinsPage() throws Exception {
        PageRequest pageable = PageRequest.of(1, 2);
        GetCoinResponse coin = new GetCoinResponse(
                "solana", "sol", "Solana", "https://example.com/sol.png",
                new BigDecimal("150.00"), null, 5, null, null, null, null);

        when(coinGeckoClient.getMarketCoins("eur", Order.VOLUME_DESC, pageable))
                .thenReturn(new SliceImpl<>(List.of(coin), pageable, true));

        mockMvc.perform(get("/crypto/prices/markets")
                        .param("currency", "EUR")
                        .param("order", "VOLUME_DESC")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("solana"))
                .andExpect(jsonPath("$.content[0].currentPrice").value(150.00))
                .andExpect(jsonPath("$.content[0].marketCapRank").value(5))
                .andExpect(jsonPath("$.content[0].current_price").doesNotExist())
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    void returnsSearchResultsUsingNormalizedQuery() throws Exception {
        SearchResponse response = new SearchResponse(List.of(
                new SearchCoinResponse("bitcoin", "Bitcoin", "BTC", 1, "thumb.png", "large.png")));

        when(coinGeckoClient.search("btc")).thenReturn(response);

        mockMvc.perform(get("/crypto/prices/search").param("query", "BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins[0].id").value("bitcoin"))
                .andExpect(jsonPath("$.coins[0].marketCapRank").value(1))
                .andExpect(jsonPath("$.coins[0].market_cap_rank").doesNotExist());
    }

    @Test
    void returnsCoinDetails() throws Exception {
        MarketDataResponse marketData = new MarketDataResponse(
                Map.of("usd", new BigDecimal("65000.50"), "brl", new BigDecimal("350000.10")),
                Map.of("usd", new BigDecimal("1280000000000")),
                new BigDecimal("1200.75"),
                new BigDecimal("1.88"));

        when(coinGeckoClient.getCoinDetails("bitcoin"))
                .thenReturn(new CoinDetailsResponse("bitcoin", "btc", "Bitcoin", 1, marketData));

        mockMvc.perform(get("/crypto/prices/coin/details/bitcoin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("bitcoin"))
                .andExpect(jsonPath("$.marketCapRank").value(1))
                .andExpect(jsonPath("$.marketData.currentPrice.usd").value(65000.50))
                .andExpect(jsonPath("$.marketData.currentPrice.brl").value(350000.10))
                .andExpect(jsonPath("$.marketData.marketCap.usd").value(1280000000000L))
                .andExpect(jsonPath("$.marketData.priceChange24h").value(1200.75))
                .andExpect(jsonPath("$.marketData.priceChangePercentage24h").value(1.88))
                .andExpect(jsonPath("$.market_data").doesNotExist());
    }

    @Test
    void returnsMarketChartInCamelCase() throws Exception {
        MarketChartResponse chart = new MarketChartResponse(
                List.of(List.of(new BigDecimal("1700000000000"), new BigDecimal("37000.5"))),
                List.of(List.of(new BigDecimal("1700000000000"), new BigDecimal("720000000000"))),
                List.of(List.of(new BigDecimal("1700000000000"), new BigDecimal("15000000000"))));

        when(coinGeckoClient.getMarketChart("bitcoin", "usd", 7, null, null)).thenReturn(chart);

        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "usd")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prices[0][1]").value(37000.5))
                .andExpect(jsonPath("$.marketCaps[0][1]").value(720000000000L))
                .andExpect(jsonPath("$.totalVolumes[0][1]").value(15000000000L))
                .andExpect(jsonPath("$.market_caps").doesNotExist());
    }

    @Test
    void returnsTrendingCoins() throws Exception {
        TrendingCoinResponse coin = new TrendingCoinResponse(
                "bonk", "Bonk", "BONK", 60, "thumb.png", "large.png", 0,
                new BigDecimal("0.0000059"), Map.of("usd", new BigDecimal("-3.27")));

        when(coinGeckoClient.getTrending()).thenReturn(new TrendingResponse(List.of(coin)));

        mockMvc.perform(get("/crypto/prices/trending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins[0].id").value("bonk"))
                .andExpect(jsonPath("$.coins[0].marketCapRank").value(60))
                .andExpect(jsonPath("$.coins[0].score").value(0))
                .andExpect(jsonPath("$.coins[0].priceUsd").value(0.0000059))
                .andExpect(jsonPath("$.coins[0].priceChangePercentage24h.usd").value(-3.27));
    }

    @Test
    void returnsGlobalMarketData() throws Exception {
        GlobalMarketResponse global = new GlobalMarketResponse(
                17397, 1476,
                Map.of("usd", new BigDecimal("2621040321355.04")),
                Map.of("usd", new BigDecimal("95133256404.37")),
                Map.of("btc", new BigDecimal("57.95")),
                new BigDecimal("-1.61"), new BigDecimal("33.06"),
                1779878351L,
                new FearAndGreedIndexResponse(44, "fear"));

        when(coinGeckoClient.getGlobalMarket()).thenReturn(global);

        mockMvc.perform(get("/crypto/prices/global"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeCryptocurrencies").value(17397))
                .andExpect(jsonPath("$.markets").value(1476))
                .andExpect(jsonPath("$.totalMarketCap.usd").value(2621040321355.04))
                .andExpect(jsonPath("$.marketCapPercentage.btc").value(57.95))
                .andExpect(jsonPath("$.marketCapChangePercentage24hUsd").value(-1.61))
                .andExpect(jsonPath("$.updatedAt").value(1779878351L))
                .andExpect(jsonPath("$.fearAndGreedIndex.sentiment").value("fear"));
    }

    @Test
    void returnsExchangeRates() throws Exception {
        ExchangeRatesResponse rates = new ExchangeRatesResponse(Map.of(
                "usd", new ExchangeRateResponse("US Dollar", "$", new BigDecimal("75817.765"), "fiat")));

        when(coinGeckoClient.getExchangeRates()).thenReturn(rates);

        mockMvc.perform(get("/crypto/prices/exchange-rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rates.usd.name").value("US Dollar"))
                .andExpect(jsonPath("$.rates.usd.value").value(75817.765))
                .andExpect(jsonPath("$.rates.usd.type").value("fiat"));
    }
}
