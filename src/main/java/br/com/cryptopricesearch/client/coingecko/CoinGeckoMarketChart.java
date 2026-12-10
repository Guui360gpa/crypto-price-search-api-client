package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resposta de /coins/{id}/market_chart e /market_chart/range no formato da CoinGecko.
 * Cada item e um par [timestamp em milissegundos, valor]. Uso restrito ao client.
 */
record CoinGeckoMarketChart(
        List<List<BigDecimal>> prices,

        @JsonProperty("market_caps")
        List<List<BigDecimal>> marketCaps,

        @JsonProperty("total_volumes")
        List<List<BigDecimal>> totalVolumes
) {

    MarketChartResponse toResponse() {
        return new MarketChartResponse(prices, marketCaps, totalVolumes);
    }
}
