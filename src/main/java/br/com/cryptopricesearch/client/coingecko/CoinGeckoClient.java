package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.controller.GetCoinResponse;
import br.com.cryptopricesearch.dto.PageResponse;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

@Component
public class CoinGeckoClient {

    private static final ParameterizedTypeReference<Map<String, Map<String, BigDecimal>>> SIMPLE_PRICE_RESPONSE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public CoinGeckoClient(RestClient coinGeckoRestClient) {
        this.restClient = coinGeckoRestClient;
    }

    public BigDecimal getPrice(String coinId, String currency) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            Map<String, Map<String, BigDecimal>> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/simple/price")
                            .queryParam("ids", coinId)
                            .queryParam("vs_currencies", normalizedCurrency)
                            .build())
                    .retrieve()
                    .body(SIMPLE_PRICE_RESPONSE);

            Map<String, BigDecimal> prices = response == null ? null : response.get(coinId);
            BigDecimal price = prices == null ? null : prices.get(normalizedCurrency);

            if (price == null) {
                throw new CoinNotFoundException();
            }

            return price;
        } catch (RestClientException exception) {
            throw new CoinGeckoUnavailableException();
        }
    }

    public PageResponse<GetCoinResponse> getMarketCoins(String currency, String order, Integer numberOfResults, Integer page) {
        return null;
    }
}
