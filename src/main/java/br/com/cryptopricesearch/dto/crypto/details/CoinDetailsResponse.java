package br.com.cryptopricesearch.dto.crypto.details;

public record CoinDetailsResponse(
        String id,
        String symbol,
        String name,
        Integer marketCapRank,
        MarketDataResponse marketData
) {
}
