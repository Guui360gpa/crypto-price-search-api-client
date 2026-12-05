package br.com.cryptopricesearch.dto.crypto;

import java.math.BigDecimal;

public record MarketDataResponse(
        BigDecimal btc,
        BigDecimal usd,
        BigDecimal eur
) {
}
