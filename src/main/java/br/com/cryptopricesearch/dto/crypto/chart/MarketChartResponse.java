package br.com.cryptopricesearch.dto.crypto.chart;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cada item das listas e um par [timestamp em milissegundos, valor].
 */
public record MarketChartResponse(
        List<List<BigDecimal>> prices,
        List<List<BigDecimal>> marketCaps,
        List<List<BigDecimal>> totalVolumes
) {
}
