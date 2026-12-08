package com.granaplus.api.service;

import com.granaplus.api.exception.ResourceNotFoundException;
import com.granaplus.api.model.Usuario;
import com.granaplus.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final String emailUsuarioTeste;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            @Value("${granaplus.usuario-teste.email:teste@granaplus.com}") String emailUsuarioTeste
    ) {
        this.usuarioRepository = usuarioRepository;
        this.emailUsuarioTeste = emailUsuarioTeste;
    }

    /**
     * Enquanto o JWT nao existe (Fase 2), todos os endpoints usam o usuario de teste criado pelo DataSeeder.
     */
    @Transactional(readOnly = true)
    public Usuario obterUsuarioTeste() {
        return usuarioRepository.findByEmail(emailUsuarioTeste)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario de teste nao encontrado. Verifique a execucao do DataSeeder."
                ));
    }

    public String getEmailUsuarioTeste() {
        return emailUsuarioTeste;
    }
}
