package br.com.cryptopricesearch.dto.crypto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record CoinDetailsResponse(
        String id,
        String symbol,
        String name,

        @JsonProperty("market_cap_rank")
        Integer marketCapRank,

        @JsonProperty("market_data")
        MarketDataResponse marketData
) {
}
