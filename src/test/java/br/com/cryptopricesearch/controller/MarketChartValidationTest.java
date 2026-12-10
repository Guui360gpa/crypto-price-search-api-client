package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.model.Interval;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class MarketChartValidationTest {

    private static final MarketChartResponse EMPTY_CHART =
            new MarketChartResponse(List.of(), List.of(), List.of());

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoinGeckoClient coinGeckoClient;

    // ---------- /market-chart ----------

    @Test
    void acceptsValidDays() throws Exception {
        when(coinGeckoClient.getMarketChart(anyString(), anyString(), anyInt(), any(), any()))
                .thenReturn(EMPTY_CHART);

        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "USD")
                        .param("days", "365")
                        .param("interval", "DAILY"))
                .andExpect(status().isOk());

        verify(coinGeckoClient).getMarketChart("bitcoin", "usd", 365, Interval.DAILY, null);
    }

    @Test
    void rejectsDaysAboveDemoLimit() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "usd")
                        .param("days", "366"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.days").exists());

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void rejectsZeroDays() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "usd")
                        .param("days", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.days").exists());

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void rejectsNonNumericDays() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "usd")
                        .param("days", "max"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.days").value("invalid value"));

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void rejectsMissingDays() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart")
                        .param("currency", "usd"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.days").exists());

        verifyNoInteractions(coinGeckoClient);
    }

    // ---------- /market-chart/range ----------

    @Test
    void acceptsValidRange() throws Exception {
        when(coinGeckoClient.getMarketChartRange(anyString(), anyString(), anyLong(), anyLong(), any(), any()))
                .thenReturn(EMPTY_CHART);

        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart/range")
                        .param("currency", "usd")
                        .param("from", "1700000000")
                        .param("to", "1700086400"))
                .andExpect(status().isOk());

        verify(coinGeckoClient).getMarketChartRange("bitcoin", "usd", 1700000000L, 1700086400L, null, null);
    }

    @Test
    void rejectsRangeWhenFromIsNotBeforeTo() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart/range")
                        .param("currency", "usd")
                        .param("from", "1700086400")
                        .param("to", "1700000000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.rangeValid").value("from must be before to"));

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void rejectsNonNumericTimestamp() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart/range")
                        .param("currency", "usd")
                        .param("from", "2024-01-01")
                        .param("to", "1700086400"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.from").value("invalid value"));

        verifyNoInteractions(coinGeckoClient);
    }

    @Test
    void rejectsMissingTimestamps() throws Exception {
        mockMvc.perform(get("/crypto/prices/bitcoin/market-chart/range")
                        .param("currency", "usd"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.from").exists())
                .andExpect(jsonPath("$.errors.to").exists());

        verifyNoInteractions(coinGeckoClient);
    }
}
