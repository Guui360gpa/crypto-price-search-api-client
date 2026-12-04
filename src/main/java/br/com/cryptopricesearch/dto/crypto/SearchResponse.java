package br.com.cryptopricesearch.dto.crypto;

import java.util.List;

public record SearchResponse(
        List<SearchCoinResponse> coins
) {
}
