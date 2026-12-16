package com.accountservice.dto;

public class TransactionResponseDto {

	private final int transactionStatusCode;
	private final String transactionStatusDescription;

	public TransactionResponseDto(int transactionStatusCode, String transactionStatusDescription) {
		this.transactionStatusCode = transactionStatusCode;
		this.transactionStatusDescription = transactionStatusDescription;
	}

	public int getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public String getTransactionStatusDescription() {
		return transactionStatusDescription;
	}
}
