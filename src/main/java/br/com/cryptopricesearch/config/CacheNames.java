package br.com.cryptopricesearch.config;

/**
 * Nomes dos caches das respostas da CoinGecko. O tempo de vida de cada um
 * fica em application.properties (crypto.cache.ttl.*).
 */
public final class CacheNames {

    public static final String PRICE = "price";
    public static final String MARKETS = "markets";
    public static final String SEARCH = "search";
    public static final String COIN_DETAILS = "coin-details";
    public static final String MARKET_CHART = "market-chart";
    public static final String MARKET_CHART_RANGE = "market-chart-range";
    public static final String TRENDING = "trending";
    public static final String GLOBAL = "global";
    public static final String EXCHANGE_RATES = "exchange-rates";

    private CacheNames() {
    }
}
