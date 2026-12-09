package br.com.cryptopricesearch.dto.crypto.chart;

import br.com.cryptopricesearch.model.Interval;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record MarketChartRangeRequest(

        @NotBlank
        String currency,

        @NotBlank
        String from,

        @NotBlank
        String to,

        Interval interval,

        @Min(0)
        @Max(18)
        Integer precision

) {
}
