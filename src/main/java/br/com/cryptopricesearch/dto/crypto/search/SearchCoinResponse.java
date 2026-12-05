package br.com.cryptopricesearch.dto.crypto.search;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SearchCoinResponse(
        String id,
        String name,
        String symbol,
        @JsonProperty("market_cap_rank")
        Integer marketCapRank,
        String thumb,
        String large
) {
}
