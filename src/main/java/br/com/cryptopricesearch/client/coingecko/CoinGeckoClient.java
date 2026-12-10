package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.exception.CoinGeckoRateLimitException;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import br.com.cryptopricesearch.exception.InvalidCoinGeckoRequestException;
import br.com.cryptopricesearch.model.Interval;
import br.com.cryptopricesearch.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.math.BigDecimal;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CoinGeckoClient {

    private final RestClient restClient;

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
            throw translateException(ex);
        }
    }

    public Slice<GetCoinResponse> getMarketCoins(String currency, Order order, Pageable pageable) {

        ParameterizedTypeReference<List<CoinGeckoMarketCoin>> responseType =
                new ParameterizedTypeReference<>() {};
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            List<CoinGeckoMarketCoin> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/coins/markets")
                            .queryParam("vs_currency",normalizedCurrency)
                            .queryParam("order",order.getValue())
                            .queryParam("per_page",pageable.getPageSize())
                            .queryParam("page",pageable.getPageNumber() + 1)
                            .build())
                    .retrieve()
                    .body(responseType);

            List<GetCoinResponse> coins = response == null
                    ? List.of()
                    : response.stream().map(CoinGeckoMarketCoin::toResponse).toList();

            // A CoinGecko pagina por page/per_page (sem offset), entao nao da para pedir um item extra
            // sem deslocar as paginas seguintes. Pagina cheia indica que pode haver proxima pagina.
            boolean hasNext = coins.size() == pageable.getPageSize();

            return new SliceImpl<>(coins, pageable, hasNext);

        }catch (RestClientException ex)  {
            throw translateException(ex);
        }
    }

    public SearchResponse search(String query){

        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        try {

            CoinGeckoSearchResult response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("query",normalizedQuery)
                            .build())
                    .retrieve()
                    .body(CoinGeckoSearchResult.class);

            return response == null ? new SearchResponse(List.of()) : response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }

    }

    public CoinDetailsResponse getCoinDetails(String coinId) {

        try {

            CoinGeckoCoinDetails response = restClient.get()
                    .uri( uriBuilder -> uriBuilder
                            .path("/coins/{id}")
                            // Por padrao a CoinGecko inclui traducoes e ate 100 tickers, nao usados aqui
                            .queryParam("localization", false)
                            .queryParam("tickers", false)
                            .build(coinId))
                    .retrieve()
                    .body(CoinGeckoCoinDetails.class);

            // 200 sem corpo e uma resposta inesperada: nao ha "detalhe vazio" que faca sentido
            if (response == null) {
                throw new CoinGeckoUnavailableException();
            }

            return response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    public MarketChartResponse getMarketChart(
            String coinId,
            String currency,
            int days,
            Interval interval,
            String precision
    ) {

        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            CoinGeckoMarketChart response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder
                                .path("/coins/{id}/market_chart")
                                .queryParam("vs_currency", normalizedCurrency)
                                .queryParam("days", days);

                        if (interval != null) {
                            uriBuilder.queryParam("interval", interval.getValue());
                        }

                        if (precision != null) {
                            uriBuilder.queryParam("precision", precision);
                        }

                        return uriBuilder.build(coinId);
                    })
                    .retrieve()
                    .body(CoinGeckoMarketChart.class);

            return response == null ? emptyChart() : response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    public MarketChartResponse getMarketChartRange(
            String coinId,
            String currency,
            long from,
            long to,
            Interval interval,
            String precision
    ) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);

        try {
            CoinGeckoMarketChart response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder
                                .path("/coins/{id}/market_chart/range")
                                .queryParam("vs_currency", normalizedCurrency)
                                .queryParam("from", from)
                                .queryParam("to", to);

                        if (interval != null) {
                            uriBuilder.queryParam("interval", interval.getValue());
                        }

                        if (precision != null) {
                            uriBuilder.queryParam("precision", precision);
                        }

                        return uriBuilder.build(coinId);
                    })
                    .retrieve()
                    .body(CoinGeckoMarketChart.class);

            return response == null ? emptyChart() : response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    public TrendingResponse getTrending() {
        try {
            CoinGeckoTrendingResult response = restClient.get()
                    .uri("/search/trending")
                    .retrieve()
                    .body(CoinGeckoTrendingResult.class);

            return response == null ? new TrendingResponse(List.of()) : response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    public GlobalMarketResponse getGlobalMarket() {
        try {
            CoinGeckoGlobalResult response = restClient.get()
                    .uri("/global")
                    .retrieve()
                    .body(CoinGeckoGlobalResult.class);

            // Sem o objeto "data" nao ha dado de mercado global que faca sentido devolver
            if (response == null || response.data() == null) {
                throw new CoinGeckoUnavailableException();
            }

            return response.data().toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    public ExchangeRatesResponse getExchangeRates() {
        try {
            CoinGeckoExchangeRates response = restClient.get()
                    .uri("/exchange_rates")
                    .retrieve()
                    .body(CoinGeckoExchangeRates.class);

            if (response == null || response.rates() == null) {
                throw new CoinGeckoUnavailableException();
            }

            return response.toResponse();

        } catch (RestClientException ex) {
            throw translateException(ex);
        }
    }

    private MarketChartResponse emptyChart() {
        return new MarketChartResponse(List.of(), List.of(), List.of());
    }

    /**
     * Converte falhas da CoinGecko em excecoes da aplicacao.
     * 404 (moeda inexistente), 400 (parametro invalido) e 429 (limite de requisicoes) recebem tratamento proprio;
     * os demais (chave invalida, 5xx, timeout, rede) indicam indisponibilidade do servico externo.
     */
    private RuntimeException translateException(RestClientException ex) {
        if (ex instanceof HttpClientErrorException.NotFound) {
            return new CoinNotFoundException();
        }
        if (ex instanceof HttpClientErrorException.BadRequest) {
            return new InvalidCoinGeckoRequestException();
        }
        if (ex instanceof HttpClientErrorException.TooManyRequests) {
            return new CoinGeckoRateLimitException();
        }
        return new CoinGeckoUnavailableException();
    }
}
