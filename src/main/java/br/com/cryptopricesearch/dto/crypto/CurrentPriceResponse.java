package br.com.cryptopricesearch.dto.crypto;

import java.math.BigDecimal;

public record CurrentPriceResponse(
        BigDecimal btc,
        BigDecimal usd,
        BigDecimal brl
) {
}
