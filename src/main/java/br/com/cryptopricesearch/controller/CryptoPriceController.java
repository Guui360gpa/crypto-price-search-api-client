package br.com.cryptopricesearch.controller;

import br.com.cryptopricesearch.dto.crypto.CryptoPriceResponse;
import br.com.cryptopricesearch.service.CryptoPriceService;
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

    @GetMapping("/{coinId}")
    public ResponseEntity<CryptoPriceResponse> getPrice(@PathVariable String coinId,
                                                        @RequestParam(defaultValue = "usd") String currency) {
        return ResponseEntity.ok(cryptoPriceService.getPrice(coinId, currency));
    }
}
