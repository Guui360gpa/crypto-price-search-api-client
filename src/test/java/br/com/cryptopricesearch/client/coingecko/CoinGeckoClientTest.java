package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CoinGeckoClientTest {

    private MockRestServiceServer mockServer;
    private CoinGeckoClient coinGeckoClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.coingecko.com/api/v3")
                .defaultHeader("x-cg-demo-api-key", "test-api-key");

        mockServer = MockRestServiceServer.bindTo(builder).build();

        RestClient restClient = builder.build();

        coinGeckoClient = new CoinGeckoClient(restClient);
    }


    @Test
    void returnsCoinPriceSuccessfully() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("x-cg-demo-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                            "bitcoin": {
                                "usd": 65000.50
                            }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        BigDecimal price = coinGeckoClient.getPrice("bitcoin", "USD");

        assertEquals(new BigDecimal("65000.50"), price);

        mockServer.verify();
    }


    @Test
    void throwsCoinNotFoundExceptionWhenPriceIsMissing() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON
                ));

        assertThrows(
                CoinNotFoundException.class,
                () -> coinGeckoClient.getPrice("bitcoin", "USD")
        );

        mockServer.verify();
    }


    @Test
    void throwsCoinGeckoUnavailableExceptionWhenApiFails() {
        mockServer.expect(requestTo(
                        "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(
                CoinGeckoUnavailableException.class,
                () -> coinGeckoClient.getPrice("bitcoin", "USD")
        );

        mockServer.verify();
    }


}