package br.com.cryptopricesearch.dto.crypto.exchange;

import java.math.BigDecimal;

public record ExchangeRateResponse(
        String name,
        String unit,

        // Cotacao em relacao ao BTC (quanto 1 BTC vale nesta moeda)
        BigDecimal value,

        // crypto, fiat ou commodity
        String type
) {
}
