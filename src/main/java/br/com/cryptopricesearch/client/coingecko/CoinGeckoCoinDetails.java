package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resposta de /coins/{id} no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoCoinDetails(
        String id,
        String symbol,
        String name,

        @JsonProperty("market_cap_rank")
        Integer marketCapRank,

        @JsonProperty("market_data")
        CoinGeckoMarketData marketData
) {

    CoinDetailsResponse toResponse() {
        return new CoinDetailsResponse(
                id, symbol, name, marketCapRank,
                marketData == null ? null : marketData.toResponse()
        );
    }
}
