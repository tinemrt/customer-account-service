package com.accountservice.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

public class AccountInquiryResponseDto {

	private final String address1;
	private final String address2;

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private final List<AccountDetailDto> checking;

	private final String customerEmail;
	private final String customerMobile;
	private final String customerName;
	private final String customerNumber;

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private final List<AccountDetailDto> savings;

	private final int transactionStatusCode;
	private final String transactionStatusDescription;

	public AccountInquiryResponseDto(String address1, String address2, List<AccountDetailDto> checking,
			String customerEmail, String customerMobile, String customerName, String customerNumber,
			List<AccountDetailDto> savings, int transactionStatusCode, String transactionStatusDescription) {
		this.address1 = address1;
		this.address2 = address2;
		this.checking = checking;
		this.customerEmail = customerEmail;
		this.customerMobile = customerMobile;
		this.customerName = customerName;
		this.customerNumber = customerNumber;
		this.savings = savings;
		this.transactionStatusCode = transactionStatusCode;
		this.transactionStatusDescription = transactionStatusDescription;
	}

	public String getAddress1() {
		return address1;
	}

	public String getAddress2() {
		return address2;
	}

	public List<AccountDetailDto> getChecking() {
		return checking;
	}

	public String getCustomerEmail() {
		return customerEmail;
	}

	public String getCustomerMobile() {
		return customerMobile;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getCustomerNumber() {
		return customerNumber;
	}

	public List<AccountDetailDto> getSavings() {
		return savings;
	}

	public int getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public String getTransactionStatusDescription() {
		return transactionStatusDescription;
	}
}
