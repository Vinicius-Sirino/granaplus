package com.granaplus.api.dto;

import com.granaplus.api.model.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(

        @NotBlank(message = "O nome da categoria e obrigatorio")
        @Size(max = 80, message = "O nome da categoria deve ter no maximo 80 caracteres")
        String nome,

        @NotNull(message = "O tipo da categoria e obrigatorio")
        TipoTransacao tipo,

        @NotBlank(message = "A cor e obrigatoria")
        @Pattern(regexp = "^#([0-9a-fA-F]{6})$", message = "A cor deve estar no formato hexadecimal, ex.: #FF6B6B")
        String cor,

        @Size(max = 255, message = "A descricao deve ter no maximo 255 caracteres")
        String descricao
) {
}
