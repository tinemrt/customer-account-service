package com.accountservice.controller;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.accountservice.dto.AccountCreationRequestDto;
import com.accountservice.dto.AccountCreationResponseDto;
import com.accountservice.dto.AccountInquiryResponseDto;
import com.accountservice.service.AccountServiceIfc;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

	private final AccountServiceIfc accountService;

	public AccountController(AccountServiceIfc accountService) {
		this.accountService = accountService;
	}

	@PostMapping
	public ResponseEntity<AccountCreationResponseDto> createAccount(
			@Valid @RequestBody AccountCreationRequestDto request) {
		AccountCreationResponseDto response = accountService.createAccount(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{customerNumber}")
	public ResponseEntity<AccountInquiryResponseDto> getCustomerAccount(
			@PathVariable("customerNumber") Long customerNumber) {
		AccountInquiryResponseDto response = accountService.getCustomerAccount(customerNumber);

		return ResponseEntity.status(HttpStatus.FOUND).body(response);
	}
}
