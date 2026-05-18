package com.app.notion_be.exception;

import com.app.notion_be.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleResourceNotFound(
            ResourceNotFoundException ex
    ) {
        ApiResponse response = new ApiResponse(
                false,
                ex.getMessage(),
                null,
                HttpStatus.NOT_FOUND.value()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

//    Handle bad request
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse> handleBadRequest(
            BadRequestException ex
    ) {
        ApiResponse response = new ApiResponse(
                false,
                ex.getMessage(),
                null,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

    }

    @ExceptionHandler(JwtExpiredException.class)
    public ResponseEntity<ApiResponse> handleJwtTokenExpiration(
            JwtExpiredException ex
    ) {
        ApiResponse response = new ApiResponse(
                false,
                ex.getMessage(),
                null,
                HttpStatus.UNAUTHORIZED.value()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(Exception.class)
    public  ResponseEntity<ApiResponse> handleGenericException(
            Exception ex
    ) {
        ApiResponse response = new ApiResponse(
                false,
                ex.getMessage(),
                null,
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
