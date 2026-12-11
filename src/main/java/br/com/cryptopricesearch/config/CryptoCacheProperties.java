package br.com.cryptopricesearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Map;

/**
 * @param defaultTtl tempo de vida de um cache sem entrada em {@code ttl}
 * @param ttl        tempo de vida por nome de cache (ver {@link CacheNames})
 * @param maxSize    entradas por cache; limita a memoria quando as chaves variam muito (busca, intervalos)
 */
@ConfigurationProperties(prefix = "crypto.cache")
public record CryptoCacheProperties(
        Duration defaultTtl,
        Map<String, Duration> ttl,
        long maxSize
) {
    public CryptoCacheProperties {
        defaultTtl = defaultTtl != null ? defaultTtl : Duration.ofMinutes(1);
        ttl = ttl != null ? Map.copyOf(ttl) : Map.of();
        maxSize = maxSize > 0 ? maxSize : 500;
    }
}
