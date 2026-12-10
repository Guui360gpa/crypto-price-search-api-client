package br.com.cryptopricesearch.dto.crypto.market;

import java.math.BigDecimal;

public record GetCoinResponse(
        String id,
        String symbol,
        String name,
        String image,
        BigDecimal currentPrice,
        BigDecimal marketCap,
        Integer marketCapRank,
        BigDecimal totalVolume,
        BigDecimal high24h,
        BigDecimal low24h,
        BigDecimal priceChangePercentage24h
) {
}
