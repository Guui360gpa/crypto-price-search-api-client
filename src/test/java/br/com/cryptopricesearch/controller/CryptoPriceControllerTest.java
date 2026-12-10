package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.details.MarketDataResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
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
                .andExpect(jsonPath("$.content[0].current_price").value(150.00))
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
                .andExpect(jsonPath("$.coins[0].market_cap_rank").value(1));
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
                .andExpect(jsonPath("$.market_data.current_price.usd").value(65000.50))
                .andExpect(jsonPath("$.market_data.current_price.brl").value(350000.10))
                .andExpect(jsonPath("$.market_data.market_cap.usd").value(1280000000000L))
                .andExpect(jsonPath("$.market_data.price_change_percentage_24h").value(1.88));
    }
}
