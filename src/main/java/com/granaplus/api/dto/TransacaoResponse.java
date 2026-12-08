package com.granaplus.api.dto;

import com.granaplus.api.model.FormaPagamento;
import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.TipoTransacao;
import com.granaplus.api.model.Transacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record TransacaoResponse(
        Long id,
        LocalDate data,
        BigDecimal valor,
        TipoTransacao tipo,
        Long categoriaId,
        String categoriaNome,
        String categoriaCor,
        FormaPagamento formaPagamento,
        StatusTransacao status,
        String descricao,
        String observacoes,
        Long usuarioId
) {

    public static TransacaoResponse from(Transacao transacao) {
        return new TransacaoResponse(
                transacao.getId(),
                transacao.getData(),
                transacao.getValor() == null ? null : transacao.getValor().setScale(2, RoundingMode.HALF_UP),
                transacao.getTipo(),
                transacao.getCategoria().getId(),
                transacao.getCategoria().getNome(),
                transacao.getCategoria().getCor(),
                transacao.getFormaPagamento(),
                transacao.getStatus(),
                transacao.getDescricao(),
                transacao.getObservacoes(),
                transacao.getUsuario().getId()
        );
    }
}
