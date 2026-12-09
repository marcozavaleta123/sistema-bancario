package com.pe.products.infraestructure.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.KafkaException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.pe.products.application.exception.AppException;
import com.pe.products.application.exception.KafkaRequestReplyTimeoutException;
import com.pe.products.domain.exception.ModelException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(
            AppException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(KafkaRequestReplyTimeoutException.class)
    public ResponseEntity<Map<String, String>> handleKafkaRequestReplyTimeout(
            KafkaRequestReplyTimeoutException ex) {
        return ResponseEntity
                .status(HttpStatus.GATEWAY_TIMEOUT)
                .body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(KafkaException.class)
    public ResponseEntity<Map<String, String>> handleKafkaUnavailable(
            KafkaException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "No fue posible comunicarse con Kafka"));
    }
    
    @ExceptionHandler(ModelException.class)
    public ResponseEntity<Map<String, String>> handleInvalidPassiveProductType(
            ModelException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", ex.getMessage()));
    }
}
