package com.granaplus.api.repository;

import com.granaplus.api.model.Meta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MetaRepository extends JpaRepository<Meta, Long> {

    List<Meta> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<Meta> findFirstByUsuarioIdAndNomeContainingIgnoreCaseOrderByIdAsc(Long usuarioId, String nome);

    Optional<Meta> findFirstByUsuarioIdOrderByIdAsc(Long usuarioId);
}
