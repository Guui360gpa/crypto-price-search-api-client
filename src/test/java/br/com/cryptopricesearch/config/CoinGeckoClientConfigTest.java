package br.com.cryptopricesearch.config;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoinGeckoClientConfigTest {

    private static final long SERVER_DELAY_MILLIS = 2_000;

    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startSlowServer() throws IOException {
        // Servidor local que simula uma CoinGecko lenta (responde apos 2 segundos)
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/", exchange -> {
            try {
                Thread.sleep(SERVER_DELAY_MILLIS);
                byte[] body = "{\"coins\":[]}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(body);
                }
            } catch (InterruptedException | IOException ignored) {
                // a conexao pode ter sido encerrada pelo cliente apos o timeout
            } finally {
                exchange.close();
            }
        });
        server.start();
        baseUrl = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void abortsSlowResponseAfterReadTimeoutAndReportsServiceUnavailable() {
        CoinGeckoClient client = clientWithReadTimeout(Duration.ofMillis(300));

        long start = System.nanoTime();
        assertThrows(CoinGeckoUnavailableException.class, () -> client.search("bitcoin"));
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - start).toMillis();

        assertTrue(elapsedMillis < SERVER_DELAY_MILLIS,
                "a chamada deveria ser interrompida pelo timeout, mas levou " + elapsedMillis + " ms");
    }

    @Test
    void waitsForResponseWithinReadTimeout() {
        CoinGeckoClient client = clientWithReadTimeout(Duration.ofSeconds(5));

        assertEquals(0, client.search("bitcoin").coins().size());
    }

    private CoinGeckoClient clientWithReadTimeout(Duration readTimeout) {
        RestClient restClient = new CoinGeckoClientConfig().coinGeckoRestClient(
                RestClient.builder(), baseUrl, "test-api-key", Duration.ofSeconds(1), readTimeout);
        return new CoinGeckoClient(restClient);
    }
}
