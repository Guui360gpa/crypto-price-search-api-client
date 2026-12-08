package br.com.cryptopricesearch.dto.crypto.chart;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record MarketChartResponse(
        List<List<BigDecimal>> prices,
        @JsonProperty("market_caps")
        List<List<BigDecimal>> marketCaps,
        @JsonProperty("total_volumes")
        List<List<BigDecimal>> totalVolumes
) {
}
