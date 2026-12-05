package br.com.cryptopricesearch.dto.crypto.details;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record MarketDataResponse(

        @JsonProperty("current_price")
        CurrentPriceResponse currentPrice,

        @JsonProperty("market_cap")
        MarketCapResponse marketCap,

        @JsonProperty("price_change_24h")
        BigDecimal priceChange24h,

        @JsonProperty("price_change_percentage_24h")
        BigDecimal priceChangePercentage24h

) {
}
