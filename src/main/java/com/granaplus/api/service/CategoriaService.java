package com.granaplus.api.service;

import com.granaplus.api.dto.CategoriaRequest;
import com.granaplus.api.dto.CategoriaResponse;
import com.granaplus.api.exception.ResourceNotFoundException;
import com.granaplus.api.model.Categoria;
import com.granaplus.api.model.Usuario;
import com.granaplus.api.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        Long usuarioId = usuarioService.obterUsuarioTeste().getId();
        return categoriaRepository.findByUsuarioIdOrderByNomeAsc(usuarioId)
                .stream()
                .map(CategoriaResponse::from)
                .toList();
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        Usuario usuario = usuarioService.obterUsuarioTeste();

        Categoria categoria = Categoria.builder()
                .nome(request.nome().trim())
                .tipo(request.tipo())
                .cor(request.cor().toUpperCase(Locale.ROOT))
                .descricao(normalizarOpcional(request.descricao()))
                .usuario(usuario)
                .build();

        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public Categoria obterDoUsuario(Long categoriaId, Long usuarioId) {
        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria nao encontrada para o usuario informado. id=" + categoriaId
                ));
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String valorNormalizado = valor.trim();
        return valorNormalizado.isEmpty() ? null : valorNormalizado;
    }
}
