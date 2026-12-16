package com.accountservice.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.accountservice.dto.TransactionResponseDto;
import com.accountservice.enums.TransactionMessage;

class GlobalExceptionHandlerTest {

	private GlobalExceptionHandler exceptionHandler;

	@BeforeEach
	void setUp() {
		exceptionHandler = new GlobalExceptionHandler();
	}

	@Test
	void handleResponseStatusException_usesExceptionReason() {
		ResponseStatusException exception = new ResponseStatusException(HttpStatus.UNAUTHORIZED,
				TransactionMessage.CUSTOMER_NOT_FOUND.getDescription());

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleResponseStatusException(exception);

		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getBody().getTransactionStatusCode());
		assertEquals(TransactionMessage.CUSTOMER_NOT_FOUND.getDescription(),
				response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleResponseStatusException_whenReasonNull_usesStatusReasonPhrase() {
		ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND);

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleResponseStatusException(exception);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals(HttpStatus.NOT_FOUND.getReasonPhrase(), response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleValidationException_whenEmailBlank_returnsEmailRequiredMessage() throws Exception {
		BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
		bindingResult.addError(new FieldError("request", "customerEmail", null, false,
				new String[] { "NotBlank" }, null, "Email is required field"));

		MethodArgumentNotValidException exception = new MethodArgumentNotValidException(mock(MethodParameter.class),
				bindingResult);

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleValidationException(exception);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(TransactionMessage.EMAIL_REQUIRED.getDescription(),
				response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleValidationException_usesFirstFieldErrorDefaultMessage() throws Exception {
		BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
		bindingResult.addError(new FieldError("request", "customerName", null, false, new String[] { "NotBlank" }, null,
				"Customer name is required field"));

		MethodArgumentNotValidException exception = new MethodArgumentNotValidException(mock(MethodParameter.class),
				bindingResult);

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleValidationException(exception);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Customer name is required field", response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleValidationException_whenNoFieldErrors_returnsGenericMessage() throws Exception {
		BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");

		MethodArgumentNotValidException exception = new MethodArgumentNotValidException(mock(MethodParameter.class),
				bindingResult);

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleValidationException(exception);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Invalid request payload", response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleUnreadableRequestException_returnsBadRequest() {
		HttpMessageNotReadableException exception = new HttpMessageNotReadableException("Unreadable",
				mock(HttpInputMessage.class));

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleUnreadableRequestException(exception);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Invalid request payload", response.getBody().getTransactionStatusDescription());
	}

	@Test
	void handleTypeMismatchException_returnsInvalidCustomerNumber() {
		MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException("abc", Long.class,
				"customerNumber", mock(MethodParameter.class), new NumberFormatException("abc"));

		ResponseEntity<TransactionResponseDto> response = exceptionHandler.handleTypeMismatchException(exception);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Invalid customer number", response.getBody().getTransactionStatusDescription());
	}
}
