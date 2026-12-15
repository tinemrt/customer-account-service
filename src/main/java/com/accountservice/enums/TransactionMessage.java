package com.accountservice.enums;

public enum TransactionMessage {
	CUSTOMER_ACCOUNT_CREATED("Customer account created"),
	CUSTOMER_ACCOUNT_FOUND("Customer Account found"),
	CUSTOMER_NOT_FOUND("Customer not found"),
	EMAIL_REQUIRED("Email is required field");

	private final String description;

	TransactionMessage(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}
}
