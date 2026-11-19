package com.desafio.votacao.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroPadrao> tratarValidacao(MethodArgumentNotValidException ex) {
        var campos = ex.getFieldErrors().stream()
                .map(CampoInvalido::new)
                .toList();

        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos", campos);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroPadrao> tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroPadrao> tratarRotaNaoEncontrada() {
        return resposta(HttpStatus.NOT_FOUND, "Recurso não encontrado");
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroPadrao> tratarConflito(ConflitoException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroPadrao> tratarFormatoInvalido(MethodArgumentTypeMismatchException ex) {
        var campo = new CampoInvalido(ex.getName(), "Formato inválido");
        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos", List.of(campo));
    }

    @ExceptionHandler(SessaoEncerradaException.class)
    public ResponseEntity<ErroPadrao> tratarSessaoEncerrada(SessaoEncerradaException ex) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    private ResponseEntity<ErroPadrao> resposta(HttpStatus status, String mensagem) {
        return resposta(status, mensagem, null);
    }

    private ResponseEntity<ErroPadrao> resposta(HttpStatus status, String mensagem, List<CampoInvalido> campos) {
        var corpo = new ErroPadrao(status.value(), status.getReasonPhrase(), mensagem, campos);
        return ResponseEntity.status(status).body(corpo);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErroPadrao(int status, String erro, String mensagem, List<CampoInvalido> camposInvalidos) {}

    public record CampoInvalido(String campo, String mensagem) {
        public CampoInvalido(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }
}