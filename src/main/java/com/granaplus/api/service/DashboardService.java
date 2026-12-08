package com.granaplus.api.service;

import com.granaplus.api.dto.DashboardResumoResponse;
import com.granaplus.api.dto.GastoCategoriaResponse;
import com.granaplus.api.dto.MetaProgressoResponse;
import com.granaplus.api.dto.TransacaoResponse;
import com.granaplus.api.model.Categoria;
import com.granaplus.api.model.Meta;
import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.TipoTransacao;
import com.granaplus.api.model.Transacao;
import com.granaplus.api.repository.MetaRepository;
import com.granaplus.api.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransacaoRepository transacaoRepository;
    private final MetaRepository metaRepository;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public DashboardResumoResponse gerarResumo() {
        Long usuarioId = usuarioService.obterUsuarioTeste().getId();
        YearMonth mesReferencia = YearMonth.now();
        LocalDate dataInicio = mesReferencia.atDay(1);
        LocalDate dataFim = mesReferencia.atEndOfMonth();

        BigDecimal totalReceitasPagas = valorOuZero(
                transacaoRepository.somarValorPorTipoEStatus(
                        usuarioId,
                        TipoTransacao.RECEITA,
                        StatusTransacao.PAGO
                )
        );
        BigDecimal totalDespesasPagas = valorOuZero(
                transacaoRepository.somarValorPorTipoEStatus(
                        usuarioId,
                        TipoTransacao.DESPESA,
                        StatusTransacao.PAGO
                )
        );

        BigDecimal saldoAtual = totalReceitasPagas.subtract(totalDespesasPagas);
        BigDecimal entradasMes = valorOuZero(
                transacaoRepository.somarValorPorTipoStatusEPeriodo(
                        usuarioId,
                        TipoTransacao.RECEITA,
                        StatusTransacao.PAGO,
                        dataInicio,
                        dataFim
                )
        );
        BigDecimal saidasMes = valorOuZero(
                transacaoRepository.somarValorPorTipoStatusEPeriodo(
                        usuarioId,
                        TipoTransacao.DESPESA,
                        StatusTransacao.PAGO,
                        dataInicio,
                        dataFim
                )
        );
        BigDecimal saldoMes = entradasMes.subtract(saidasMes);
        BigDecimal percentualPoupado = calcularPercentual(saldoMes, entradasMes);

        List<Transacao> transacoesPagasNoMes = transacaoRepository
                .findByUsuarioIdAndStatusAndDataBetweenOrderByDataDescIdDesc(
                        usuarioId,
                        StatusTransacao.PAGO,
                        dataInicio,
                        dataFim
                );
        List<GastoCategoriaResponse> gastosPorCategoria = calcularGastosPorCategoria(
                transacoesPagasNoMes,
                saidasMes
        );

        List<TransacaoResponse> ultimasMovimentacoes = transacaoRepository
                .findTop5ByUsuarioIdAndStatusOrderByDataDescIdDesc(usuarioId, StatusTransacao.PAGO)
                .stream()
                .map(TransacaoResponse::from)
                .toList();

        MetaProgressoResponse metaReserva = buscarMetaReserva(usuarioId);

        return new DashboardResumoResponse(
                mesReferencia.getMonthValue(),
                mesReferencia.getYear(),
                formatarMoeda(saldoAtual),
                formatarMoeda(entradasMes),
                formatarMoeda(saidasMes),
                formatarMoeda(saldoMes),
                percentualPoupado,
                gastosPorCategoria,
                ultimasMovimentacoes,
                metaReserva
        );
    }

    private List<GastoCategoriaResponse> calcularGastosPorCategoria(
            List<Transacao> transacoes,
            BigDecimal totalSaidas
    ) {
        Map<Long, Categoria> categorias = new LinkedHashMap<>();
        Map<Long, BigDecimal> totais = new LinkedHashMap<>();

        for (Transacao transacao : transacoes) {
            if (transacao.getTipo() != TipoTransacao.DESPESA) {
                continue;
            }
            Categoria categoria = transacao.getCategoria();
            categorias.putIfAbsent(categoria.getId(), categoria);
            totais.merge(categoria.getId(), transacao.getValor(), BigDecimal::add);
        }

        List<GastoCategoriaResponse> gastos = new ArrayList<>();
        for (Categoria categoria : categorias.values()) {
            BigDecimal total = totais.getOrDefault(categoria.getId(), BigDecimal.ZERO);
            gastos.add(new GastoCategoriaResponse(
                    categoria.getId(),
                    categoria.getNome(),
                    categoria.getCor(),
                    formatarMoeda(total),
                    calcularPercentual(total, totalSaidas)
            ));
        }

        gastos.sort(Comparator.comparing(GastoCategoriaResponse::total).reversed());
        return gastos;
    }

    private MetaProgressoResponse buscarMetaReserva(Long usuarioId) {
        Optional<Meta> meta = metaRepository
                .findFirstByUsuarioIdAndNomeContainingIgnoreCaseOrderByIdAsc(usuarioId, "Reserva");

        if (meta.isEmpty()) {
            meta = metaRepository.findFirstByUsuarioIdOrderByIdAsc(usuarioId);
        }

        return meta.map(MetaProgressoResponse::from).orElse(null);
    }

    private BigDecimal calcularPercentual(BigDecimal parte, BigDecimal total) {
        if (parte == null || total == null || total.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return parte.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal valorOuZero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private BigDecimal formatarMoeda(BigDecimal valor) {
        return valorOuZero(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
