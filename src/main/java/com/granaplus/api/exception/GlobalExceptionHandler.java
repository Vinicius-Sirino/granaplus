package com.granaplus.api.exception;

import com.granaplus.api.dto.CampoErroResponse;
import com.granaplus.api.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErroResponse> tratarRecursoNaoEncontrado(
            ResourceNotFoundException excecao,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.NOT_FOUND, excecao.getMessage(), request, List.of());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(
            RegraNegocioException excecao,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.BAD_REQUEST, excecao.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(
            MethodArgumentNotValidException excecao,
            HttpServletRequest request
    ) {
        List<CampoErroResponse> campos = excecao.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::paraCampoErro)
                .sorted(Comparator.comparing(CampoErroResponse::campo))
                .toList();

        return responder(HttpStatus.BAD_REQUEST, "Dados da requisicao invalidos", request, campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(
            HttpMessageNotReadableException excecao,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisicao invalido. Verifique o formato dos campos e os valores de enum aceitos.",
                request,
                List.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarParametroInvalido(
            MethodArgumentTypeMismatchException excecao,
            HttpServletRequest request
    ) {
        String mensagem = "Parametro '%s' com valor invalido: %s".formatted(
                excecao.getName(),
                excecao.getValue()
        );
        return responder(HttpStatus.BAD_REQUEST, mensagem, request, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarViolacaoIntegridade(
            DataIntegrityViolationException excecao,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.CONFLICT,
                "A operacao viola uma restricao de integridade dos dados.",
                request,
                List.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(
            Exception excecao,
            HttpServletRequest request
    ) {
        log.error("Erro inesperado ao processar a requisicao {}", request.getRequestURI(), excecao);
        return responder(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado. Consulte os logs da aplicacao.",
                request,
                List.of()
        );
    }

    private CampoErroResponse paraCampoErro(FieldError erro) {
        return new CampoErroResponse(erro.getField(), erro.getDefaultMessage());
    }

    private ResponseEntity<ErroResponse> responder(
            HttpStatus status,
            String mensagem,
            HttpServletRequest request,
            List<CampoErroResponse> campos
    ) {
        ErroResponse corpo = new ErroResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                campos
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
