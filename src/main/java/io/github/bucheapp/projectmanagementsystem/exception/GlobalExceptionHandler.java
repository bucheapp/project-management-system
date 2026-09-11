package io.github.bucheapp.projectmanagementsystem.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.bucheapp.projectmanagementsystem.dto.response.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ErrorResponse> handleApiException(
			ApiException e) {

		ErrorResponse response = new ErrorResponse(
			e.getStatus().value(),
			e.getCode()
		);

		return ResponseEntity
				.status(e.getStatus())
				.body(response);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationException(
			MethodArgumentNotValidException e) {

		String errorCode = e.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(FieldError::getDefaultMessage)
				.findFirst()
				.orElse("VALIDATION_ERROR");

		ErrorResponse response = new ErrorResponse(
			HttpStatus.BAD_REQUEST.value(),
			errorCode
		);

		return ResponseEntity
				.badRequest()
				.body(response);
	}
}
