package com.antigravity.scriptcast.shared;

import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.DuplicateApplicationException;
import com.antigravity.scriptcast.service.shared.exception.InvalidStateTransitionException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(404)
                .body(ApiResponse.error(new ApiError("NOT_FOUND", ex.getMessage(), null)));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(404)
                .body(ApiResponse.error(new ApiError("NOT_FOUND", ex.getMessage(), null)));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(403)
                .body(ApiResponse.error(new ApiError("FORBIDDEN", ex.getMessage(), null)));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(401)
                .body(ApiResponse.error(new ApiError("UNAUTHORIZED", ex.getMessage(), null)));
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidState(InvalidStateTransitionException ex) {
        return ResponseEntity.status(422)
                .body(ApiResponse.error(new ApiError("INVALID_STATE_TRANSITION", ex.getMessage(), null)));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(ObjectOptimisticLockingFailureException ex) {
        return ResponseEntity.status(409)
                .body(ApiResponse.error(new ApiError("CONFLICT", "Resource was modified by another user.", null)));
    }

    @ExceptionHandler(DuplicateApplicationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateApplicationException ex) {
        return ResponseEntity.status(409)
                .body(ApiResponse.error(new ApiError("DUPLICATE_APPLICATION", ex.getMessage(), null)));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflictEx(ConflictException ex) {
        return ResponseEntity.status(409)
                .body(ApiResponse.error(new ApiError("CONFLICT", ex.getMessage(), null)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiError("VALIDATION_ERROR", fe.getDefaultMessage(), fe.getField()))
                .toList();
        return ResponseEntity.status(400).body(ApiResponse.error(errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(500)
                .body(ApiResponse.error(new ApiError("INTERNAL_ERROR", "An unexpected error occurred", null)));
    }
}
