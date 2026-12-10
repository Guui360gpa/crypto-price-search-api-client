package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.search.SearchCoinResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Moeda retornada por /search no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoSearchCoin(
        String id,
        String name,
        String symbol,

        @JsonProperty("market_cap_rank")
        Integer marketCapRank,

        String thumb,
        String large
) {

    SearchCoinResponse toResponse() {
        return new SearchCoinResponse(id, name, symbol, marketCapRank, thumb, large);
    }
}
