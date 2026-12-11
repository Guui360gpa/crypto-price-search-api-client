package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.config.CacheNames;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
        "spring.cache.type=caffeine",
        "crypto.cache.ttl.global=1m",
        "crypto.cache.ttl.trending=5m",
        "crypto.cache.ttl.search=10m"
})
class CryptoPriceCacheTest {

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private CoinGeckoClient coinGeckoClient;

    @BeforeEach
    void clearCaches() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @Test
    void callsCoinGeckoOnceForRepeatedRequests() {
        when(coinGeckoClient.getTrending()).thenReturn(new TrendingResponse(List.of()));

        cryptoPriceService.getTrending();
        cryptoPriceService.getTrending();
        cryptoPriceService.getTrending();

        verify(coinGeckoClient, times(1)).getTrending();
    }

    @Test
    void cachesEachArgumentCombinationSeparately() {
        when(coinGeckoClient.getPrice("bitcoin", "usd")).thenReturn(new BigDecimal("65000"));
        when(coinGeckoClient.getPrice("bitcoin", "brl")).thenReturn(new BigDecimal("350000"));

        assertEquals(new BigDecimal("65000"), cryptoPriceService.getPrice("bitcoin", "usd").price());
        assertEquals(new BigDecimal("350000"), cryptoPriceService.getPrice("bitcoin", "brl").price());
        assertEquals(new BigDecimal("65000"), cryptoPriceService.getPrice("bitcoin", "usd").price());

        verify(coinGeckoClient, times(1)).getPrice("bitcoin", "usd");
        verify(coinGeckoClient, times(1)).getPrice("bitcoin", "brl");
    }

    @Test
    void doesNotCacheErrors() {
        when(coinGeckoClient.getTrending())
                .thenThrow(new CoinGeckoUnavailableException())
                .thenReturn(new TrendingResponse(List.of()));

        assertThrows(CoinGeckoUnavailableException.class, () -> cryptoPriceService.getTrending());
        cryptoPriceService.getTrending();

        // A falha nao ficou guardada: a segunda requisicao voltou a consultar a CoinGecko
        verify(coinGeckoClient, times(2)).getTrending();
    }

    @Test
    void concurrentRequestsShareASingleCoinGeckoCall() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        when(coinGeckoClient.getTrending()).thenAnswer(invocation -> {
            release.await(5, TimeUnit.SECONDS);
            return new TrendingResponse(List.of());
        });

        List<CompletableFuture<TrendingResponse>> requests = IntStream.range(0, 8)
                .mapToObj(i -> CompletableFuture.supplyAsync(cryptoPriceService::getTrending))
                .toList();
        Thread.sleep(200);
        release.countDown();
        CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new)).get(5, TimeUnit.SECONDS);

        verify(coinGeckoClient, times(1)).getTrending();
    }

    @Test
    void appliesConfiguredTimeToLivePerCache() {
        assertEquals(Duration.ofMinutes(1), expireAfterWrite(CacheNames.GLOBAL));
        assertEquals(Duration.ofMinutes(5), expireAfterWrite(CacheNames.TRENDING));
        assertEquals(Duration.ofMinutes(10), expireAfterWrite(CacheNames.SEARCH));
    }

    private Duration expireAfterWrite(String cacheName) {
        Cache<Object, Object> nativeCache = ((CaffeineCache) cacheManager.getCache(cacheName)).getNativeCache();
        return nativeCache.policy().expireAfterWrite().orElseThrow().getExpiresAfter();
    }
}
