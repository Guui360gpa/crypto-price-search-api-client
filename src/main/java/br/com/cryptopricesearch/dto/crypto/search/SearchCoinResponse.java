package br.com.cryptopricesearch.dto.crypto.search;

public record SearchCoinResponse(
        String id,
        String name,
        String symbol,
        Integer marketCapRank,
        String thumb,
        String large
) {
}
