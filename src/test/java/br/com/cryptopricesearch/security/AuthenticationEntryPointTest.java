package br.com.cryptopricesearch.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthenticationEntryPointTest {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private JwtService jwtService;

    @Test
    void returnsUnauthorizedProblemDetailWhenTokenIsMissing() throws Exception {
        HttpResponse<String> response = send("/crypto/prices/markets", null);

        assertEquals(401, response.statusCode());
        assertEquals("Bearer", response.headers().firstValue("WWW-Authenticate").orElse(null));
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/problem+json"));
        assertTrue(response.body().contains("\"title\":\"Unauthorized\""));
    }

    @Test
    void returnsUnauthorizedWhenTokenIsInvalid() throws Exception {
        HttpResponse<String> response = send("/crypto/prices/markets", "invalid-token");

        assertEquals(401, response.statusCode());
    }

    @Test
    void doesNotReturnUnauthorizedForErrorsOfAuthenticatedRequests() throws Exception {
        // Parametro obrigatorio "query" ausente: o erro (400) nao pode ser mascarado como 401
        String token = jwtService.generateToken("user@example.com");

        HttpResponse<String> response = send("/crypto/prices/search", token);

        assertEquals(400, response.statusCode());
    }

    private HttpResponse<String> send(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
