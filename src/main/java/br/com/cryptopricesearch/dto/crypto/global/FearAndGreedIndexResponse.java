package br.com.cryptopricesearch.dto.crypto.global;

public record FearAndGreedIndexResponse(
        // De 0 a 100
        Integer value,

        // extreme_fear, fear, neutral, greed ou extreme_greed
        String sentiment
) {
}
