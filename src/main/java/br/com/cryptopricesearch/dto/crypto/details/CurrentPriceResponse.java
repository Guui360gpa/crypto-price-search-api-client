package br.com.cryptopricesearch.dto.crypto.details;

import java.math.BigDecimal;

public record CurrentPriceResponse(
        BigDecimal btc,
        BigDecimal usd,
        BigDecimal brl
) {
}
