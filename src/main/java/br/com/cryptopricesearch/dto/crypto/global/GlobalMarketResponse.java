package br.com.cryptopricesearch.dto.crypto.global;

import java.math.BigDecimal;
import java.util.Map;

public record GlobalMarketResponse(
        Integer activeCryptocurrencies,

        // Numero de exchanges
        Integer markets,

        // Chave: moeda de cotacao; valor: capitalizacao total do mercado
        Map<String, BigDecimal> totalMarketCap,

        // Chave: moeda de cotacao; valor: volume total em 24h
        Map<String, BigDecimal> totalVolume,

        // Chave: moeda (ex.: "btc"); valor: participacao percentual na capitalizacao total
        Map<String, BigDecimal> marketCapPercentage,

        BigDecimal marketCapChangePercentage24hUsd,
        BigDecimal volumeChangePercentage24hUsd,

        // UNIX timestamp em segundos
        Long updatedAt,

        FearAndGreedIndexResponse fearAndGreedIndex
) {
}
