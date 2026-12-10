package br.com.cryptopricesearch.dto.crypto.details;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

public record MarketDataResponse(

        // Chave: moeda de cotacao (ex.: "usd", "brl"); valor: preco atual nessa moeda
        @JsonProperty("current_price")
        Map<String, BigDecimal> currentPrice,

        // Chave: moeda de cotacao; valor: capitalizacao de mercado nessa moeda
        @JsonProperty("market_cap")
        Map<String, BigDecimal> marketCap,

        @JsonProperty("price_change_24h")
        BigDecimal priceChange24h,

        @JsonProperty("price_change_percentage_24h")
        BigDecimal priceChangePercentage24h

) {
}
