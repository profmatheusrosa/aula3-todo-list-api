package com.andrade.todo_list_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

/**
 * TRATADOR GLOBAL DE EXCEÇÕES
 * 
 * Esta classe captura TODAS as exceções lançadas pelos controllers
 * e retorna respostas HTTP apropriadas.
 * 
 * O QUE É @RestControllerAdvice?
 * - Intercepta exceções de TODOS os controllers
 * - Permite tratar erros de forma centralizada
 * - Evita ter que tratar exceções em cada controller
 * 
 * COMO FUNCIONA:
 * 1. Uma exceção é lançada em qualquer controller
 * 2. Spring procura por um @ExceptionHandler que trate esse tipo de exceção
 * 3. Se encontrar, executa o método correspondente
 * 4. Retorna uma resposta HTTP apropriada
 * 
 * TIPOS DE EXCEÇÕES TRATADAS:
 * 
 * 1. ResponseStatusException:
 *    - Exceções criadas pelo desenvolvedor com status HTTP específico
 *    - Exemplo: throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task não encontrada")
 *    - Retorna o status e mensagem da exceção
 * 
 * 2. MethodArgumentNotValidException:
 *    - Exceção lançada quando validação de dados falha (@NotNull, @NotBlank, etc.)
 *    - Retorna lista de erros de validação
 *    - Status: 400 Bad Request
 * 
 * 3. Exception (qualquer outra):
 *    - Captura qualquer exceção não tratada
 *    - Imprime stack trace no console (para debug)
 *    - Retorna status 500 Internal Server Error
 * 
 * EXEMPLO DE FLUXO:
 * 
 * Controller:
 *   throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task não encontrada");
 * 
 * GlobalExceptionHandler:
 *   @ExceptionHandler(ResponseStatusException.class)
 *   → Retorna: HTTP 404 com corpo "Task não encontrada"
 * 
 * Cliente recebe:
 *   HTTP 404 Not Found
 *   "Task não encontrada"
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(msg);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
