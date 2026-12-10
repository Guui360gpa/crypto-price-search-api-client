package br.com.cryptopricesearch.dto.crypto.exchange;

import java.util.Map;

public record ExchangeRatesResponse(
        // Chave: codigo da moeda (ex.: "usd", "eth", "xau")
        Map<String, ExchangeRateResponse> rates
) {
}
