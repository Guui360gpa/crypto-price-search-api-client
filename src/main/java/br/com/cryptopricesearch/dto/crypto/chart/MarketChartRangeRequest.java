package br.com.cryptopricesearch.dto.crypto.chart;

import br.com.cryptopricesearch.model.Interval;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MarketChartRangeRequest(

        @NotBlank
        String currency,

        // UNIX timestamp em segundos
        @NotNull
        @Positive
        Long from,

        // UNIX timestamp em segundos
        @NotNull
        @Positive
        Long to,

        Interval interval,

        @Min(0)
        @Max(18)
        Integer precision

) {

    @AssertTrue(message = "from must be before to")
    public boolean isRangeValid() {
        return from == null || to == null || from < to;
    }
}
