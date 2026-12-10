package br.com.cryptopricesearch.dto.crypto.trending;

import java.math.BigDecimal;
import java.util.Map;

public record TrendingCoinResponse(
        String id,
        String name,
        String symbol,
        Integer marketCapRank,
        String thumb,
        String large,

        // Posicao no ranking de tendencia da CoinGecko (comeca em 0)
        Integer score,

        BigDecimal priceUsd,

        // Chave: moeda (ex.: "usd", "btc"); valor: variacao percentual em 24h
        Map<String, BigDecimal> priceChangePercentage24h
) {
}
