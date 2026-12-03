package br.com.cryptopricesearch.dto.crypto;

import java.math.BigDecimal;

public record GetPriceResponse(String coinId, String currency, BigDecimal price) {
}
