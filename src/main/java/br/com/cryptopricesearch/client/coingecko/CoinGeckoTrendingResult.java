package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.trending.TrendingCoinResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Resposta de /search/trending no formato da CoinGecko. Uso restrito ao client.
 * Apenas as moedas sao lidas; NFTs e categorias, tambem retornados pela CoinGecko, sao ignorados.
 */
record CoinGeckoTrendingResult(List<Coin> coins) {

    TrendingResponse toResponse() {
        if (coins == null) {
            return new TrendingResponse(List.of());
        }
        return new TrendingResponse(coins.stream()
                .filter(coin -> coin.item() != null)
                .map(coin -> coin.item().toResponse())
                .toList());
    }

    record Coin(Item item) {
    }

    record Item(
            String id,
            String name,
            String symbol,

            @JsonProperty("market_cap_rank")
            Integer marketCapRank,

            String thumb,
            String large,
            Integer score,
            Data data
    ) {

        TrendingCoinResponse toResponse() {
            return new TrendingCoinResponse(
                    id, name, symbol, marketCapRank, thumb, large, score,
                    data == null ? null : data.price(),
                    data == null ? null : data.priceChangePercentage24h()
            );
        }
    }

    record Data(
            // Preco em USD
            BigDecimal price,

            @JsonProperty("price_change_percentage_24h")
            Map<String, BigDecimal> priceChangePercentage24h
    ) {
    }
}
