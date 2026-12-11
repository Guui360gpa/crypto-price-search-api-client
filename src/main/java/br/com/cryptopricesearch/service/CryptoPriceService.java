package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.config.CacheNames;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRangeRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.price.GetPriceResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.model.Interval;
import br.com.cryptopricesearch.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * As respostas ficam em cache (ver CacheConfig). Com sync = true, varias requisicoes
 * simultaneas pela mesma chave geram uma unica chamada a CoinGecko: as demais esperam o resultado.
 */
@Service
@RequiredArgsConstructor
public class CryptoPriceService {

    private final CoinGeckoClient coinGeckoClient;

    @Cacheable(cacheNames = CacheNames.PRICE, sync = true)
    public GetPriceResponse getPrice(String coinId, String currency) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);
        BigDecimal price = coinGeckoClient.getPrice(coinId, normalizedCurrency);

        return new GetPriceResponse(coinId, normalizedCurrency, price);
    }

    @Cacheable(cacheNames = CacheNames.MARKETS, sync = true)
    public Slice<GetCoinResponse> getMarketCoins(String currency, Order order, Pageable pageable) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        return  coinGeckoClient.getMarketCoins(normalizedCurrency, order, pageable);
    }

    @Cacheable(cacheNames = CacheNames.SEARCH, sync = true)
    public SearchResponse search (String query) {
        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        return coinGeckoClient.search(normalizedQuery);
    }

    @Cacheable(cacheNames = CacheNames.COIN_DETAILS, sync = true)
    public CoinDetailsResponse getCoinDetails (String coinId) {
        return coinGeckoClient.getCoinDetails(coinId);
    }

    @Cacheable(cacheNames = CacheNames.MARKET_CHART, sync = true)
    public MarketChartResponse getMarketChart(String coinId, MarketChartRequest request) {
        String normalizedCurrency = request.currency().toLowerCase(Locale.ROOT);

        String precision = request.precision() != null
                ? request.precision().toString()
                : null;

        return coinGeckoClient.getMarketChart(
                coinId,
                normalizedCurrency,
                request.days(),
                request.interval(),
                precision
        );
    }

    @Cacheable(cacheNames = CacheNames.MARKET_CHART_RANGE, sync = true)
    public MarketChartResponse getMarketChartRange(String coinId, MarketChartRangeRequest request) {

        String normalizedCurrency = request.currency().toLowerCase(Locale.ROOT);

        String precision = request.precision() != null ?
                request.precision().toString() : null;

        return coinGeckoClient.getMarketChartRange(
                coinId,
                normalizedCurrency,
                request.from(),
                request.to(),
                request.interval(),
                precision
        );
    }

    @Cacheable(cacheNames = CacheNames.TRENDING, sync = true)
    public TrendingResponse getTrending() {
        return coinGeckoClient.getTrending();
    }

    @Cacheable(cacheNames = CacheNames.GLOBAL, sync = true)
    public GlobalMarketResponse getGlobalMarket() {
        return coinGeckoClient.getGlobalMarket();
    }

    @Cacheable(cacheNames = CacheNames.EXCHANGE_RATES, sync = true)
    public ExchangeRatesResponse getExchangeRates() {
        return coinGeckoClient.getExchangeRates();
    }
}
