package com.inmuebles.inmuebles_api.exception.handler;

import com.inmuebles.inmuebles_api.exception.EmailAlreadyExistsException;
import com.inmuebles.inmuebles_api.exception.ContractNotFoundException;
import com.inmuebles.inmuebles_api.exception.ContractOverlapException;
import com.inmuebles.inmuebles_api.exception.ContractReferenceConflictException;
import com.inmuebles.inmuebles_api.exception.InvalidContractException;
import com.inmuebles.inmuebles_api.exception.InvalidCredentialsException;
import com.inmuebles.inmuebles_api.exception.InvalidTenantDocumentException;
import com.inmuebles.inmuebles_api.exception.PropertyNotFoundException;
import com.inmuebles.inmuebles_api.exception.PropertyTypeInUseException;
import com.inmuebles.inmuebles_api.exception.PropertyTypeNotFoundException;
import com.inmuebles.inmuebles_api.exception.TenantNotFoundException;
import com.inmuebles.inmuebles_api.exception.PaymentNotFoundException;
import com.inmuebles.inmuebles_api.exception.PaymentConflictException;
import com.inmuebles.inmuebles_api.exception.InvalidReportRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler({PropertyNotFoundException.class, PropertyTypeNotFoundException.class, TenantNotFoundException.class, ContractNotFoundException.class, PaymentNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({ContractOverlapException.class, ContractReferenceConflictException.class, PaymentConflictException.class})
    public ResponseEntity<Map<String, Object>> handleContractConflict(RuntimeException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({InvalidContractException.class, InvalidReportRequestException.class})
    public ResponseEntity<Map<String, Object>> handleInvalidRequest(RuntimeException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PropertyTypeInUseException.class)
    public ResponseEntity<Map<String, Object>> handlePropertyTypeInUse(PropertyTypeInUseException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Parámetros de consulta inválidos");
    }

    @ExceptionHandler(InvalidTenantDocumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidTenantDocument(InvalidTenantDocumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(
            InvalidCredentialsException ex
    ) {
        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex
    ) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos de entrada inválidos");

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(
            Exception ex
    ) {
        log.error("Unhandled API exception", ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno en el servidor"
        );
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex
    ) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message
    ) {
        Map<String, Object> body = Map.of(
                "timestamp",
                LocalDateTime.now(),
                "status",
                status.value(),
                "error",
                status.getReasonPhrase(),
                "message",
                message
        );

        return ResponseEntity.status(status)
                .body(body);
    }
}
