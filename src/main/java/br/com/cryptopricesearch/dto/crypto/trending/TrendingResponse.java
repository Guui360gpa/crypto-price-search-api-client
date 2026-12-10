package br.com.cryptopricesearch.dto.crypto.trending;

import java.util.List;

public record TrendingResponse(
        List<TrendingCoinResponse> coins
) {
}
