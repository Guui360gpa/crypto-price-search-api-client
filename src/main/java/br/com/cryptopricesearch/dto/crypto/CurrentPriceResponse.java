package br.com.cryptopricesearch.dto.crypto;

import java.math.BigDecimal;

public record CurrencyPriceResponse(
        BigDecimal usd,
        BigDecimal brl
) {
}
