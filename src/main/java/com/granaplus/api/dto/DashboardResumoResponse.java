package com.granaplus.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResumoResponse(
        int mesReferencia,
        int anoReferencia,
        BigDecimal saldoAtual,
        BigDecimal entradasMes,
        BigDecimal saidasMes,
        BigDecimal saldoMes,
        BigDecimal percentualPoupado,
        List<GastoCategoriaResponse> gastosPorCategoria,
        List<TransacaoResponse> ultimasMovimentacoes,
        MetaProgressoResponse metaReserva
) {
}
