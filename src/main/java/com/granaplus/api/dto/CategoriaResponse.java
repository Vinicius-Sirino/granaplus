package com.granaplus.api.dto;

import com.granaplus.api.model.Categoria;
import com.granaplus.api.model.TipoTransacao;

public record CategoriaResponse(
        Long id,
        String nome,
        TipoTransacao tipo,
        String cor,
        String descricao,
        Long usuarioId
) {

    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getTipo(),
                categoria.getCor(),
                categoria.getDescricao(),
                categoria.getUsuario().getId()
        );
    }
}
