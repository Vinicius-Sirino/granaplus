package com.granaplus.api.dto;

import java.math.BigDecimal;

public record GastoCategoriaResponse(
        Long categoriaId,
        String nome,
        String cor,
        BigDecimal total,
        BigDecimal percentual
) {
}
