package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CryptoPriceService {

    private final CoinGeckoClient coinGeckoClient;

    public GetPriceResponse getPrice(String coinId, String currency) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);
        BigDecimal price = coinGeckoClient.getPrice(coinId, normalizedCurrency);

        return new GetPriceResponse(coinId, normalizedCurrency, price);
    }

    public Slice<GetCoinResponse> getMarketCoins(String currency, Order order, Pageable pageable) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        return  coinGeckoClient.getMarketCoins(normalizedCurrency, order, pageable);
    }

    public SearchResponse search (String query) {
        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        return coinGeckoClient.search(normalizedQuery);
    }

    public CoinDetailsResponse getCoinDetails (String coinId) {
        return coinGeckoClient.getCoinDetails(coinId);
    }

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

    public TrendingResponse getTrending() {
        return coinGeckoClient.getTrending();
    }

    public GlobalMarketResponse getGlobalMarket() {
        return coinGeckoClient.getGlobalMarket();
    }

    public ExchangeRatesResponse getExchangeRates() {
        return coinGeckoClient.getExchangeRates();
    }
}
