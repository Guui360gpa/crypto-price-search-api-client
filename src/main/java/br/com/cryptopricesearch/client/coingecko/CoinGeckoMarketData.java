package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.details.MarketDataResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Objeto market_data de /coins/{id} no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoMarketData(

        @JsonProperty("current_price")
        Map<String, BigDecimal> currentPrice,

        @JsonProperty("market_cap")
        Map<String, BigDecimal> marketCap,

        @JsonProperty("price_change_24h")
        BigDecimal priceChange24h,

        @JsonProperty("price_change_percentage_24h")
        BigDecimal priceChangePercentage24h
) {

    MarketDataResponse toResponse() {
        return new MarketDataResponse(currentPrice, marketCap, priceChange24h, priceChangePercentage24h);
    }
}
