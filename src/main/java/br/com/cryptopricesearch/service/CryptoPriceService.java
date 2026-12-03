package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.controller.GetCoinResponse;
import br.com.cryptopricesearch.dto.PageResponse;
import br.com.cryptopricesearch.dto.crypto.CryptoPriceResponse;
import br.com.cryptopricesearch.dto.crypto.GetPriceResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class CryptoPriceService {

    private final CoinGeckoClient coinGeckoClient;

    public CryptoPriceService(CoinGeckoClient coinGeckoClient) {
        this.coinGeckoClient = coinGeckoClient;
    }

    public GetPriceResponse getPrice(String coinId, String currency) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);
        BigDecimal price = coinGeckoClient.getPrice(coinId, normalizedCurrency);

        return new GetPriceResponse(coinId, normalizedCurrency, price);
    }

    public PageResponse<GetCoinResponse> getMarketCoins(String currency, String order, Integer numberOfResults, Integer page) {
        String normalizedCurrency = currency.toLowerCase(Locale.ROOT);
        PageResponse<GetCoinResponse> response = coinGeckoClient.getMarketCoins(currency, order, numberOfResults, page);

        return response;
    }
}
