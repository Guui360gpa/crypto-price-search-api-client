package br.com.cryptopricesearch.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Cache em memoria das respostas da CoinGecko.
 *
 * Sem ele, cada visitante gera chamadas proprias e todos dividem a mesma cota do plano Demo.
 * Com ele, o consumo depende do tempo, e nao do numero de usuarios: cada consulta distinta
 * chega a CoinGecko no maximo uma vez por TTL.
 *
 * Erros nao sao guardados (uma excecao nunca entra no cache), entao uma falha
 * passageira da CoinGecko nao fica presa ate o TTL expirar.
 *
 * O tipo do cache vem de spring.cache.type: caffeine na aplicacao, none nos testes.
 */
@Configuration
@EnableCaching
@EnableConfigurationProperties(CryptoCacheProperties.class)
public class CacheConfig {

    @Bean
    public CacheManagerCustomizer<CaffeineCacheManager> caffeineCacheCustomizer(CryptoCacheProperties properties) {
        return cacheManager -> {
            // Rede de seguranca: um cache sem TTL configurado ainda expira
            cacheManager.setCaffeine(builder(properties.defaultTtl(), properties.maxSize()));
            properties.ttl().forEach((name, ttl) ->
                    cacheManager.registerCustomCache(name, builder(ttl, properties.maxSize()).build()));
        };
    }

    private static Caffeine<Object, Object> builder(Duration ttl, long maxSize) {
        return Caffeine.newBuilder()
                .expireAfterWrite(ttl)
                .maximumSize(maxSize);
    }
}
