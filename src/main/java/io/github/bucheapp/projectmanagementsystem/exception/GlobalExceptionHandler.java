package io.github.bucheapp.projectmanagementsystem.exception;

import org.springframework.http.ResponseEntity;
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
}