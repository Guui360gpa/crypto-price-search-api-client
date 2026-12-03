package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.client.coingecko.CoinGeckoClient;
import br.com.cryptopricesearch.dto.crypto.CryptoPriceResponse;
import br.com.cryptopricesearch.dto.crypto.GetPriceResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CryptoPriceServiceTest {

    @Mock
    private CoinGeckoClient coinGeckoClient;

    @InjectMocks
    private CryptoPriceService cryptoPriceService;

    @Test
    void returnsPriceUsingNormalizedCurrency() {
        when(coinGeckoClient.getPrice("bitcoin", "usd")).thenReturn(new BigDecimal("65000.50"));

        GetPriceResponse response = cryptoPriceService.getPrice("bitcoin", "USD");

        assertEquals("bitcoin", response.coinId());
        assertEquals("usd", response.currency());
        assertEquals(new BigDecimal("65000.50"), response.price());
    }
}
