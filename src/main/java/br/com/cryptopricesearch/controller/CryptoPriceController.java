package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRangeRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartRequest;
import br.com.cryptopricesearch.dto.crypto.chart.MarketChartResponse;
import br.com.cryptopricesearch.dto.crypto.details.CoinDetailsResponse;
import br.com.cryptopricesearch.dto.crypto.exchange.ExchangeRatesResponse;
import br.com.cryptopricesearch.dto.crypto.global.GlobalMarketResponse;
import br.com.cryptopricesearch.dto.crypto.market.GetCoinResponse;
import br.com.cryptopricesearch.dto.crypto.price.GetPriceResponse;
import br.com.cryptopricesearch.dto.crypto.search.SearchResponse;
import br.com.cryptopricesearch.dto.crypto.trending.TrendingResponse;
import br.com.cryptopricesearch.model.Order;
import br.com.cryptopricesearch.service.CryptoPriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crypto/prices")
@RequiredArgsConstructor
public class CryptoPriceController {

    private final CryptoPriceService cryptoPriceService;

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

    @GetMapping("/{coinId}/market-chart")
    public MarketChartResponse getMarketChart(
            @PathVariable String coinId,
            @Valid @ModelAttribute MarketChartRequest request
    ) {
        return cryptoPriceService.getMarketChart(coinId, request);
    }

    @GetMapping("/{coinId}/market-chart/range")
    public MarketChartResponse getMarketChartRange(
            @PathVariable String coinId,
            @Valid @ModelAttribute MarketChartRangeRequest request
    ) {
        return cryptoPriceService.getMarketChartRange(coinId, request);
    }

    @GetMapping("/trending")
    public ResponseEntity<TrendingResponse> getTrending() {
        return ResponseEntity.ok(cryptoPriceService.getTrending());
    }

    @GetMapping("/global")
    public ResponseEntity<GlobalMarketResponse> getGlobalMarket() {
        return ResponseEntity.ok(cryptoPriceService.getGlobalMarket());
    }

    @GetMapping("/exchange-rates")
    public ResponseEntity<ExchangeRatesResponse> getExchangeRates() {
        return ResponseEntity.ok(cryptoPriceService.getExchangeRates());
    }
}
