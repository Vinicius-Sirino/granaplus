package com.granaplus.api.repository;

import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.TipoTransacao;
import com.granaplus.api.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    List<Transacao> findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(
            Long usuarioId,
            LocalDate dataInicio,
            LocalDate dataFim
    );

    List<Transacao> findByUsuarioIdAndStatusAndDataBetweenOrderByDataDescIdDesc(
            Long usuarioId,
            StatusTransacao status,
            LocalDate dataInicio,
            LocalDate dataFim
    );

    List<Transacao> findTop5ByUsuarioIdAndStatusOrderByDataDescIdDesc(
            Long usuarioId,
            StatusTransacao status
    );

    Optional<Transacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("""
            select sum(t.valor)
            from Transacao t
            where t.usuario.id = :usuarioId
              and t.tipo = :tipo
              and t.status = :status
            """)
    BigDecimal somarValorPorTipoEStatus(
            @Param("usuarioId") Long usuarioId,
            @Param("tipo") TipoTransacao tipo,
            @Param("status") StatusTransacao status
    );

    @Query("""
            select sum(t.valor)
            from Transacao t
            where t.usuario.id = :usuarioId
              and t.tipo = :tipo
              and t.status = :status
              and t.data between :dataInicio and :dataFim
            """)
    BigDecimal somarValorPorTipoStatusEPeriodo(
            @Param("usuarioId") Long usuarioId,
            @Param("tipo") TipoTransacao tipo,
            @Param("status") StatusTransacao status,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );
}
