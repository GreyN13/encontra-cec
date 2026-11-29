package com.cec.encontra.infra;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class TratadorDeErros {

    public record Erro(String mensagem) { }

    public record ErroCampo(String campo, String mensagem) { }

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public ResponseEntity<Erro> tratarErro404(RegistroNaoEncontradoException e) {
        return ResponseEntity.status(404).body(new Erro(e.getMessage()));
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<Erro> tratarErro409(ConflitoException e) {
        return ResponseEntity.status(409).body(new Erro(e.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Erro> tratarViolacaoIntegridade() {
        return ResponseEntity.status(409).body(new Erro("A operação viola uma regra de unicidade ou relacionamento"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<ErroCampo>> tratarErro400(MethodArgumentNotValidException e) {
        var erros = e.getFieldErrors().stream()
                .map(f -> new ErroCampo(f.getField(), f.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(erros);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Erro> tratarArgumentoInvalido(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new Erro(e.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Erro> tratarRequisicaoInvalida() {
        return ResponseEntity.badRequest().body(new Erro("Requisição inválida: verifique o formato dos dados enviados"));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Erro> tratarEntityNotFound(EntityNotFoundException e) {
        log.warn("Entidade não encontrada: {}", e.getMessage());
        return ResponseEntity.status(404).body(new Erro("Registro não encontrado"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Erro> tratarErroInesperado(Exception e) {
        log.error("Erro interno inesperado", e);
        return ResponseEntity.status(500).body(new Erro("Erro interno inesperado. Tente novamente mais tarde."));
    }
}
