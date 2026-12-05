package br.com.cryptopricesearch.dto.crypto.search;

import java.util.List;

public record SearchResponse(
        List<SearchCoinResponse> coins
) {
}
