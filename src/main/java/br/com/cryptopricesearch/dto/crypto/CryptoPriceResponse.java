package br.com.cryptopricesearch.dto.crypto;

import java.math.BigDecimal;

public record CryptoPriceResponse(String coinId, String currency, BigDecimal price) {
}
