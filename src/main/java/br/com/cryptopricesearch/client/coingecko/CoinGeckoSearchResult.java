package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;

import java.util.List;

/**
 * Resposta de /search no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoSearchResult(List<CoinGeckoSearchCoin> coins) {

    SearchResponse toResponse() {
        if (coins == null) {
            return new SearchResponse(List.of());
        }
        return new SearchResponse(coins.stream().map(CoinGeckoSearchCoin::toResponse).toList());
    }
}
