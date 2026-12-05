package br.com.cryptopricesearch.dto.crypto.details;

import java.math.BigDecimal;

public record MarketCapResponse(
        BigDecimal btc,
        BigDecimal usd,
        BigDecimal eur
) {
}
