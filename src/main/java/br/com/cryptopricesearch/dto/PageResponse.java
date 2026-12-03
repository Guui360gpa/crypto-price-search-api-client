package br.com.cryptopricesearch.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        Integer currentPage,
        Integer pageSize,
        Boolean hasNext,
        Boolean hasPrevious
) {
}
