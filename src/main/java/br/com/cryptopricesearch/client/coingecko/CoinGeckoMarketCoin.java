package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Item de /coins/markets no formato da CoinGecko (snake_case). Uso restrito ao client.
 */
record CoinGeckoMarketCoin(
        String id,
        String symbol,
        String name,
        String image,

        @JsonProperty("current_price")
        BigDecimal currentPrice,

        @JsonProperty("market_cap")
        BigDecimal marketCap,

        @JsonProperty("market_cap_rank")
        Integer marketCapRank,

        @JsonProperty("total_volume")
        BigDecimal totalVolume,

        @JsonProperty("high_24h")
        BigDecimal high24h,

        @JsonProperty("low_24h")
        BigDecimal low24h,

        @JsonProperty("price_change_percentage_24h")
        BigDecimal priceChangePercentage24h
) {

    GetCoinResponse toResponse() {
        return new GetCoinResponse(
                id, symbol, name, image,
                currentPrice, marketCap, marketCapRank, totalVolume,
                high24h, low24h, priceChangePercentage24h
        );
    }
}
