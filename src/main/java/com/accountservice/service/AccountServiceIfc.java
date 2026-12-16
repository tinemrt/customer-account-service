package com.accountservice.service;

import com.accountservice.dto.AccountCreationRequestDto;
import com.accountservice.dto.AccountCreationResponseDto;
import com.accountservice.dto.AccountInquiryResponseDto;

public interface AccountServiceIfc {

	AccountCreationResponseDto createAccount(AccountCreationRequestDto request);
	AccountInquiryResponseDto getCustomerAccount(Long customerNumber);
}
