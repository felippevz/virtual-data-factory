package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.services.RegraNegocioException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Todos os erros saem como JSON: {"erro": "mensagem"}
@RestControllerAdvice
public class RestExceptionHandler {

    // RN38: registro inexistente
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(EntityNotFoundException e) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // Regra de negócio violada (a mensagem traz o código da regra, ex.: "RN03: ...")
    @ExceptionHandler({RegraNegocioException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> badRequest(RuntimeException e) {
        return erro(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // Corpo com JSON inválido (ex.: data fora do formato "2026-05-16T03:40:00" ou status inexistente)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException e) {
        return erro(HttpStatus.BAD_REQUEST, "JSON inválido no corpo da requisição");
    }

    // Parâmetro da URL inválido (ex.: /motores/status/XYZ ou /motores/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return erro(HttpStatus.BAD_REQUEST, "Valor inválido para '" + e.getName() + "': " + e.getValue());
    }

    // RN37: ex.: apagar um motor que ainda tem passagens, ou número de série repetido
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException e) {
        return erro(HttpStatus.CONFLICT,
                "Violação de integridade no banco: registro com dados ligados a ele, valor repetido ou campo obrigatório vazio");
    }

    private ResponseEntity<Map<String, String>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}
