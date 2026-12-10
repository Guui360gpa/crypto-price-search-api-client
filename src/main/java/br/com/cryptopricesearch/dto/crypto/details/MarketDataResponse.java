package br.com.cryptopricesearch.dto.crypto.details;

import java.math.BigDecimal;
import java.util.Map;

public record MarketDataResponse(

        // Chave: moeda de cotacao (ex.: "usd", "brl"); valor: preco atual nessa moeda
        Map<String, BigDecimal> currentPrice,

        // Chave: moeda de cotacao; valor: capitalizacao de mercado nessa moeda
        Map<String, BigDecimal> marketCap,

        BigDecimal priceChange24h,

        BigDecimal priceChangePercentage24h

) {
}
