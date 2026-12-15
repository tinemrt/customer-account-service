package com.accountservice.dto;

public class AccountCreationResponseDto {

	private final Long customerNumber;
	private final int transactionStatusCode;
	private final String transactionStatusDescription;

	public AccountCreationResponseDto(Long customerNumber, int transactionStatusCode,
			String transactionStatusDescription) {
		this.customerNumber = customerNumber;
		this.transactionStatusCode = transactionStatusCode;
		this.transactionStatusDescription = transactionStatusDescription;
	}

	public Long getCustomerNumber() {
		return customerNumber;
	}

	public int getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public String getTransactionStatusDescription() {
		return transactionStatusDescription;
	}
}
