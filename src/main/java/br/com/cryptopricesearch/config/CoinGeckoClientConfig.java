package br.com.cryptopricesearch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;


@Configuration
public class CoinGeckoClientConfig {

    @Bean
    public RestClient coinGeckoRestClient(RestClient.Builder builder,
                                          @Value("${coingecko.base-url}") String baseUrl,
                                          @Value("${coingecko.api-key}") String apiKey) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("x-cg-demo-api-key", apiKey)
                .build();
    }
}