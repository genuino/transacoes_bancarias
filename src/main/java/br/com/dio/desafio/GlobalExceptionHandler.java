package br.com.dio.desafio;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.ai.tool.execution.ToolExecutionException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	// Captura IllegalArgumentException (como a validação de dia útil/cotação não encontrada)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Erro de validação/regra de negócio: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    // Captura exceções genéricas que venham a ocorrer na aplicação
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        log.error("Erro interno no servidor: {}", ex.getMessage(), ex);
        
        // Pega a causa raiz se existir (útil para exceções embrulhadas pelo Spring AI / ToolExecutionException)
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        
        return ResponseEntity.internalServerError()
                .body("Erro interno: " + cause.getMessage());
    }
    
    @ExceptionHandler(ToolExecutionException.class)
    public ResponseEntity<String> handleToolExecutionException(ToolExecutionException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof IllegalArgumentException) {
            return ResponseEntity.badRequest().body(cause.getMessage());
        }
        return ResponseEntity.internalServerError().body(ex.getMessage());
    }
}
