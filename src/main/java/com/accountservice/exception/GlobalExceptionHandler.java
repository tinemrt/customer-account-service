package com.accountservice.exception;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.accountservice.dto.TransactionResponseDto;
import com.accountservice.enums.TransactionMessage;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LogManager.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<TransactionResponseDto> handleResponseStatusException(ResponseStatusException exception) {
		HttpStatus status = exception.getStatus();
		String description = exception.getReason();

		if (description == null) {
			description = status.getReasonPhrase();
		}

		LOGGER.warn("Request failed with HTTP status {}", status.value());

		return buildErrorResponse(status, description);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<TransactionResponseDto> handleValidationException(MethodArgumentNotValidException exception) {
		LOGGER.warn("Account creation request validation failed");

		for (FieldError fieldError : exception.getBindingResult().getFieldErrors("customerEmail")) {
			if ("NotBlank".equals(fieldError.getCode())) {
				return buildErrorResponse(HttpStatus.BAD_REQUEST, TransactionMessage.EMAIL_REQUIRED.getDescription());
			}
		}

		FieldError fieldError = exception.getBindingResult().getFieldError();
		String description = "Invalid request payload";

		if (fieldError != null && fieldError.getDefaultMessage() != null) {
			description = fieldError.getDefaultMessage();
		}

		return buildErrorResponse(HttpStatus.BAD_REQUEST, description);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<TransactionResponseDto> handleUnreadableRequestException(
			HttpMessageNotReadableException exception) {
		LOGGER.warn("Request payload could not be read");

		return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request payload");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<TransactionResponseDto> handleTypeMismatchException(
			MethodArgumentTypeMismatchException exception) {
		LOGGER.warn("Invalid customer number format");

		return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid customer number");
	}

	private ResponseEntity<TransactionResponseDto> buildErrorResponse(HttpStatus status, String description) {
		TransactionResponseDto response = new TransactionResponseDto(status.value(), description);

		return ResponseEntity.status(status).body(response);
	}
}
