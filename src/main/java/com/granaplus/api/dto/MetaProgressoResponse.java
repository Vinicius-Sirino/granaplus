package com.granaplus.api.dto;

import com.granaplus.api.model.Meta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record MetaProgressoResponse(
        Long metaId,
        String nome,
        BigDecimal valorAlvo,
        BigDecimal valorAtual,
        BigDecimal valorRestante,
        BigDecimal percentual,
        LocalDate prazo
) {

    public static MetaProgressoResponse from(Meta meta) {
        BigDecimal valorAlvo = meta.getValorAlvo() == null ? BigDecimal.ZERO : meta.getValorAlvo();
        BigDecimal valorAtual = meta.getValorAtual() == null ? BigDecimal.ZERO : meta.getValorAtual();

        BigDecimal valorRestante = valorAlvo.subtract(valorAtual).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal percentual = valorAlvo.signum() == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : valorAtual.multiply(BigDecimal.valueOf(100))
                        .divide(valorAlvo, 2, RoundingMode.HALF_UP);

        return new MetaProgressoResponse(
                meta.getId(),
                meta.getNome(),
                valorAlvo.setScale(2, RoundingMode.HALF_UP),
                valorAtual.setScale(2, RoundingMode.HALF_UP),
                valorRestante,
                percentual,
                meta.getPrazo()
        );
    }
}
