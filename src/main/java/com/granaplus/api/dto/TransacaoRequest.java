package com.granaplus.api.dto;

import com.granaplus.api.model.FormaPagamento;
import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.TipoTransacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(

        @NotNull(message = "A data da transacao e obrigatoria")
        LocalDate data,

        @NotNull(message = "O valor da transacao e obrigatorio")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "O valor deve ter no maximo 8 digitos inteiros e 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "O tipo da transacao e obrigatorio")
        TipoTransacao tipo,

        @NotNull(message = "A categoria e obrigatoria")
        Long categoriaId,

        FormaPagamento formaPagamento,

        StatusTransacao status,

        @NotBlank(message = "A descricao e obrigatoria")
        @Size(max = 255, message = "A descricao deve ter no maximo 255 caracteres")
        String descricao,

        @Size(max = 500, message = "As observacoes devem ter no maximo 500 caracteres")
        String observacoes
) {
}
