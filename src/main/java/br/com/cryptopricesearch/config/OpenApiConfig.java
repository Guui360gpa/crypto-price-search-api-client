package br.com.cryptopricesearch.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacao OpenAPI: todos os endpoints exigem o JWT (botao "Authorize" no Swagger UI),
 * exceto os que removem o requisito explicitamente, como o AuthController.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Crypto Price Search API",
                version = "v1",
                description = "Consulta de dados de criptomoedas integrada a CoinGecko"
        ),
        security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
)
@SecurityScheme(
        name = OpenApiConfig.BEARER_AUTH,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";
}
