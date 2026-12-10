package br.com.cryptopricesearch.client.coingecko;

import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRateResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resposta de /exchange_rates no formato da CoinGecko. Uso restrito ao client.
 */
record CoinGeckoExchangeRates(Map<String, Rate> rates) {

    ExchangeRatesResponse toResponse() {
        // LinkedHashMap preserva a ordem em que a CoinGecko lista as moedas
        Map<String, ExchangeRateResponse> converted = new LinkedHashMap<>();
        rates.forEach((currency, rate) -> converted.put(currency, rate.toResponse()));
        return new ExchangeRatesResponse(converted);
    }

    record Rate(String name, String unit, BigDecimal value, String type) {

        ExchangeRateResponse toResponse() {
            return new ExchangeRateResponse(name, unit, value, type);
        }
    }
}
