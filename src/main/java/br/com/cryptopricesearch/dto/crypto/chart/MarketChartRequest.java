package br.com.cryptopricesearch.dto.crypto.chart;

import br.com.cryptopricesearch.model.Interval;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MarketChartRequest(

        @NotBlank
        String currency,

        // Plano Demo da CoinGecko: historico limitado aos ultimos 365 dias ("max" nao e suportado)
        @NotNull
        @Min(1)
        @Max(365)
        Integer days,

        Interval interval,

        @Min(0)
        @Max(18)
        Integer precision

) {
}
