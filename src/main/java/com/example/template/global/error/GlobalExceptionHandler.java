package com.example.template.global.error;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.template.global.error.exception.GeneralErrorCode;
import com.example.template.global.error.exception.GlobalException;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@Hidden // Swagger 충돌 방지를 위해 문서화 예외를 둔다
public class GlobalExceptionHandler {

	@ExceptionHandler(GlobalException.class)
	public ResponseEntity<ErrorResponse> customHandleException(GlobalException e, HttpServletRequest request) {
		log.error("errorCode: {}, url: {}, message: {}", e.getErrorCode(), request.getRequestURI(), e.getMessage());
		return ErrorResponse.toResponseEntity(e.getErrorCode());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(Exception e, HttpServletRequest request) {
		log.error("url: {}, message: {}", request.getRequestURI(), e.getMessage());
		return ErrorResponse.toResponseEntity(GeneralErrorCode.INTERNAL_SERVER_ERROR_500);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleValidationException(
		MethodArgumentNotValidException e, HttpServletRequest request) {

		Map<String, String> errors = new HashMap<>();

		// e.getBindingResult()
		// 	.getFieldErrors()
		// 	.forEach(error ->
		// 		errors.put(error.getField(), error.getDefaultMessage())
		// 	);

		e.getBindingResult().getAllErrors().forEach((error)-> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});

		return ResponseEntity
			.badRequest()
			.body(errors);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleException(IllegalArgumentException e, HttpServletRequest request) {
		log.error("url: {}, message: {}", request.getRequestURI(), e.getMessage());
		return ErrorResponse.toResponseEntity(GeneralErrorCode.BAD_REQUEST_400);
	}

}
