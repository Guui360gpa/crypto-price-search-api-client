package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.global.FearAndGreedIndexResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Resposta de /global no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoGlobalResult(Data data) {

    record Data(
            @JsonProperty("active_cryptocurrencies")
            Integer activeCryptocurrencies,

            Integer markets,

            @JsonProperty("total_market_cap")
            Map<String, BigDecimal> totalMarketCap,

            @JsonProperty("total_volume")
            Map<String, BigDecimal> totalVolume,

            @JsonProperty("market_cap_percentage")
            Map<String, BigDecimal> marketCapPercentage,

            @JsonProperty("market_cap_change_percentage_24h_usd")
            BigDecimal marketCapChangePercentage24hUsd,

            @JsonProperty("volume_change_percentage_24h_usd")
            BigDecimal volumeChangePercentage24hUsd,

            @JsonProperty("updated_at")
            Long updatedAt,

            @JsonProperty("fear_and_greed_index")
            FearAndGreedIndex fearAndGreedIndex
    ) {

        GlobalMarketResponse toResponse() {
            return new GlobalMarketResponse(
                    activeCryptocurrencies, markets,
                    totalMarketCap, totalVolume, marketCapPercentage,
                    marketCapChangePercentage24hUsd, volumeChangePercentage24hUsd,
                    updatedAt,
                    fearAndGreedIndex == null ? null : fearAndGreedIndex.toResponse()
            );
        }
    }

    record FearAndGreedIndex(Integer value, String sentiment) {

        FearAndGreedIndexResponse toResponse() {
            return new FearAndGreedIndexResponse(value, sentiment);
        }
    }
}
