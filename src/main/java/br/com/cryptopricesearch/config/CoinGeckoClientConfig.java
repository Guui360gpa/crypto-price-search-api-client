package br.com.cryptopricesearch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;


@Configuration
public class CoinGeckoClientConfig {

    @Bean
    public RestClient coinGeckoRestClient(RestClient.Builder builder,
                                          @Value("${coingecko.base-url}") String baseUrl,
                                          @Value("${coingecko.api-key}") String apiKey,
                                          @Value("${coingecko.connect-timeout}") Duration connectTimeout,
                                          @Value("${coingecko.read-timeout}") Duration readTimeout) {
        // Sem timeout, uma CoinGecko lenta prenderia a requisicao indefinidamente.
        // Ao estourar, o RestClient lanca ResourceAccessException, que o client converte em 503.
        // Sem retry: toda chamada conta no limite do plano Demo, mesmo as que falham.
        HttpClientSettings settings = HttpClientSettings.defaults()
                .withTimeouts(connectTimeout, readTimeout);

        return builder
                .baseUrl(baseUrl)
                .defaultHeader("x-cg-demo-api-key", apiKey)
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .build();
    }
}
