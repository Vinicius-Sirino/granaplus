package com.granaplus.api.service;

import com.granaplus.api.dto.TransacaoRequest;
import com.granaplus.api.dto.TransacaoResponse;
import com.granaplus.api.exception.RegraNegocioException;
import com.granaplus.api.exception.ResourceNotFoundException;
import com.granaplus.api.model.Categoria;
import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.Transacao;
import com.granaplus.api.model.Usuario;
import com.granaplus.api.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar(Integer mes, Integer ano) {
        Long usuarioId = usuarioService.obterUsuarioTeste().getId();

        List<Transacao> transacoes;
        if (mes != null || ano != null) {
            validarFiltroPeriodo(mes, ano);
            YearMonth periodo = YearMonth.of(ano, mes);
            LocalDate dataInicio = periodo.atDay(1);
            LocalDate dataFim = periodo.atEndOfMonth();
            transacoes = transacaoRepository.findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(
                    usuarioId,
                    dataInicio,
                    dataFim
            );
        } else {
            transacoes = transacaoRepository.findByUsuarioIdOrderByDataDescIdDesc(usuarioId);
        }

        return transacoes.stream().map(TransacaoResponse::from).toList();
    }

    @Transactional
    public TransacaoResponse criar(TransacaoRequest request) {
        Usuario usuario = usuarioService.obterUsuarioTeste();
        Categoria categoria = categoriaService.obterDoUsuario(request.categoriaId(), usuario.getId());
        validarCategoriaCompativel(categoria, request);

        Transacao transacao = Transacao.builder()
                .data(request.data())
                .valor(formatarMoeda(request.valor()))
                .tipo(request.tipo())
                .categoria(categoria)
                .formaPagamento(request.formaPagamento())
                .status(request.status() == null ? StatusTransacao.PENDENTE : request.status())
                .descricao(request.descricao().trim())
                .observacoes(normalizarOpcional(request.observacoes()))
                .usuario(usuario)
                .build();

        return TransacaoResponse.from(transacaoRepository.save(transacao));
    }

    @Transactional
    public TransacaoResponse atualizar(Long id, TransacaoRequest request) {
        Long usuarioId = usuarioService.obterUsuarioTeste().getId();
        Transacao transacao = buscarDoUsuario(id, usuarioId);

        Categoria categoria = categoriaService.obterDoUsuario(request.categoriaId(), usuarioId);
        validarCategoriaCompativel(categoria, request);

        transacao.setData(request.data());
        transacao.setValor(formatarMoeda(request.valor()));
        transacao.setTipo(request.tipo());
        transacao.setCategoria(categoria);
        transacao.setFormaPagamento(request.formaPagamento());
        transacao.setStatus(request.status() == null ? transacao.getStatus() : request.status());
        transacao.setDescricao(request.descricao().trim());
        transacao.setObservacoes(normalizarOpcional(request.observacoes()));

        return TransacaoResponse.from(transacaoRepository.save(transacao));
    }

    @Transactional
    public void excluir(Long id) {
        Long usuarioId = usuarioService.obterUsuarioTeste().getId();
        Transacao transacao = buscarDoUsuario(id, usuarioId);
        transacaoRepository.delete(transacao);
    }

    private Transacao buscarDoUsuario(Long id, Long usuarioId) {
        return transacaoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transacao nao encontrada para o usuario informado. id=" + id
                ));
    }

    private void validarFiltroPeriodo(Integer mes, Integer ano) {
        if (mes == null || ano == null) {
            throw new RegraNegocioException("Informe o mes e o ano juntos para filtrar as transacoes.");
        }
        if (mes < 1 || mes > 12) {
            throw new RegraNegocioException("O mes deve estar entre 1 e 12.");
        }
    }

    private void validarCategoriaCompativel(Categoria categoria, TransacaoRequest request) {
        if (categoria.getTipo() != request.tipo()) {
            throw new RegraNegocioException(
                    "A categoria '%s' e do tipo %s e nao pode ser usada em uma transacao do tipo %s."
                            .formatted(categoria.getNome(), categoria.getTipo(), request.tipo())
            );
        }
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String valorNormalizado = valor.trim();
        return valorNormalizado.isEmpty() ? null : valorNormalizado;
    }

    private BigDecimal formatarMoeda(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
