package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.dto.crypto.CryptoPriceResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class CryptoPriceService {

    private final CoinGeckoClient coinGeckoClient;

    public CryptoPriceService(CoinGeckoClient coinGeckoClient) {
        this.coinGeckoClient = coinGeckoClient;
    }

    public CryptoPriceResponse getPrice(String coinId, String currency) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);
        BigDecimal price = coinGeckoClient.getPrice(coinId, normalizedCurrency);

        return new CryptoPriceResponse(coinId, normalizedCurrency, price);
    }
}
