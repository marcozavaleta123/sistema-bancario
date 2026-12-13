package com.pe.clients.infraestructure.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.pe.clients.application.exception.AppException;
import com.pe.clients.domain.exception.ModelException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void handleAppExceptionReturnsConflict() {
    ResponseEntity<Map<String, String>> response =
        handler.handleBusinessException(new AppException("duplicado"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).containsEntry("message", "duplicado");
  }

  @Test
  void handleModelExceptionReturnsConflict() {
    ResponseEntity<Map<String, String>> response =
        handler.handleBusinessException(new ModelException("tipo invalido"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).containsEntry("message", "tipo invalido");
  }

}
