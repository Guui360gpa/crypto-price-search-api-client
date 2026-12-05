package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.price.GetPriceResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.model.Order;
import br.com.cryptopricesearch.service.CryptoPriceService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/crypto/prices")
public class CryptoPriceController {

    private final CryptoPriceService cryptoPriceService;

    public CryptoPriceController(CryptoPriceService cryptoPriceService) {
        this.cryptoPriceService = cryptoPriceService;
    }

    @GetMapping("/coin/{coinId}")
    public ResponseEntity<GetPriceResponse> getPrice(@PathVariable String coinId,
                                                     @RequestParam(defaultValue = "usd") String currency) {
        return ResponseEntity.ok(cryptoPriceService.getPrice(coinId, currency));
    }

    @GetMapping("/markets")
    public ResponseEntity<Slice<GetCoinResponse>> getMarketCoins(
            @RequestParam(defaultValue = "usd") String currency,
            @RequestParam(defaultValue = "MARKET_CAP_DESC") Order order,
            @PageableDefault(size = 10) Pageable pageable) {
           return ResponseEntity.ok(cryptoPriceService.getMarketCoins(currency,order,pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> search(@RequestParam String query) {
        return ResponseEntity.ok(cryptoPriceService.search(query));
    }

    @GetMapping("/coin/details/{coinId}")
    public ResponseEntity<CoinDetailsResponse> getCoinDetails (@PathVariable String coinId) {
        return ResponseEntity.ok(cryptoPriceService.getCoinDetails(coinId));
    }


}
