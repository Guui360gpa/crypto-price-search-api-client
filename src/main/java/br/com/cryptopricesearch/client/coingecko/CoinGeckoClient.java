package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.controller.GetCoinResponse;
import br.com.cryptopricesearch.dto.PageResponse;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import br.com.cryptopricesearch.model.Order;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class CoinGeckoClient {

    private final RestClient restClient;

    public CoinGeckoClient(RestClient coinGeckoRestClient) {
        this.restClient = coinGeckoRestClient;
    }

    public BigDecimal getPrice(String coinId, String currency) {

        ParameterizedTypeReference<Map<String, Map<String, BigDecimal>>> responseType =
                new ParameterizedTypeReference<>() {};

        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            Map<String, Map<String, BigDecimal>> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/simple/price")
                            .queryParam("ids", coinId)
                            .queryParam("vs_currencies", normalizedCurrency)
                            .build())
                    .retrieve()
                    .body(responseType);

            Map<String, BigDecimal> prices = response == null ? null : response.get(coinId);
            BigDecimal price = prices == null ? null : prices.get(normalizedCurrency);

            if (price == null) {
                throw new CoinNotFoundException();
            }

            return price;
        } catch (RestClientException ex) {
            throw new CoinGeckoUnavailableException();
        }
    }

    public PageResponse<GetCoinResponse> getMarketCoins(String currency, Order order, Integer numberOfResults, Integer page) {

        ParameterizedTypeReference<List<GetCoinResponse>> responseType =
                new ParameterizedTypeReference<>() {};
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            List<GetCoinResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/coins/markets")
                            .queryParam("vs_currency",normalizedCurrency)
                            .queryParam("order",order.getValue())
                            .queryParam("per_page",numberOfResults)
                            .queryParam("page",page)
                            .build())
                    .retrieve()
                    .body(responseType);

            List<GetCoinResponse> coins = response == null ? List.of() : response;

            boolean hasNext = coins.size() == numberOfResults;
            boolean hasPrevious = page > 1;

            return new PageResponse<>(
                    coins,
                    page,
                    numberOfResults,
                    hasNext,
                    hasPrevious
            );

        }catch (RestClientException ex)  {
            throw new CoinGeckoUnavailableException();
        }
    }
}
