package br.com.cryptopricesearch.dto.crypto.details;

import com.fasterxml.jackson.annotation.JsonProperty;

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
