package com.accountservice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.accountservice.dto.AccountCreationRequestDto;
import com.accountservice.dto.AccountCreationResponseDto;
import com.accountservice.dto.AccountDetailDto;
import com.accountservice.dto.AccountInquiryResponseDto;
import com.accountservice.entity.AccountVo;
import com.accountservice.entity.CustomerVo;
import com.accountservice.enums.AccountType;
import com.accountservice.enums.TransactionMessage;
import com.accountservice.repository.AccountRepositoryIfc;
import com.accountservice.repository.CustomerRepositoryIfc;
import com.accountservice.service.AccountServiceIfc;

@Service
public class AccountServiceImpl implements AccountServiceIfc {

	private static final Logger LOGGER = LogManager.getLogger(AccountServiceImpl.class);

	private final AccountRepositoryIfc accountRepository;
	private final CustomerRepositoryIfc customerRepository;
	private final BigDecimal initialBalance;

	public AccountServiceImpl(AccountRepositoryIfc accountRepository, CustomerRepositoryIfc customerRepository,
			@Value("${account.initial-balance}") BigDecimal initialBalance) {
		this.accountRepository = accountRepository;
		this.customerRepository = customerRepository;
		this.initialBalance = initialBalance;
	}

	@Override
	@Transactional
	public AccountCreationResponseDto createAccount(AccountCreationRequestDto request) {
		CustomerVo customer = new CustomerVo();
		customer.setAddress1(request.getAddress1());
		customer.setAddress2(request.getAddress2());
		customer.setCustomerEmail(request.getCustomerEmail());
		customer.setCustomerMobile(request.getCustomerMobile());
		customer.setCustomerName(request.getCustomerName());

		customer = customerRepository.save(customer);

		AccountVo account = new AccountVo();
		account.setAccountType(request.getAccountType());
		account.setAvailableBalance(initialBalance);
		account.setCustomer(customer);

		accountRepository.save(account);

		LOGGER.info("Customer account created");

		return new AccountCreationResponseDto(customer.getCustomerNumber(), HttpStatus.CREATED.value(),
				TransactionMessage.CUSTOMER_ACCOUNT_CREATED.getDescription());
	}

	@Override
	@Transactional(readOnly = true)
	public AccountInquiryResponseDto getCustomerAccount(Long customerNumber) {
		CustomerVo customer = customerRepository.findById(customerNumber)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
						TransactionMessage.CUSTOMER_NOT_FOUND.getDescription()));

		List<AccountVo> accounts = accountRepository.findByCustomerCustomerNumber(customerNumber);

		List<AccountDetailDto> checking = new ArrayList<>();
		List<AccountDetailDto> savings = new ArrayList<>();

		for (AccountVo account : accounts) {
			AccountDetailDto accountDetail = new AccountDetailDto(account.getAccountNumber(),
					account.getAccountType().getDescription(), account.getAvailableBalance());

			if (AccountType.S == account.getAccountType()) {
				savings.add(accountDetail);
			} else {
				checking.add(accountDetail);
			}
		}

		LOGGER.info("Customer account found");

		return new AccountInquiryResponseDto(customer.getAddress1(), customer.getAddress2(), checking,
				customer.getCustomerEmail(), customer.getCustomerMobile(), customer.getCustomerName(),
				customer.getCustomerNumber().toString(), savings, HttpStatus.FOUND.value(),
				TransactionMessage.CUSTOMER_ACCOUNT_FOUND.getDescription());
	}
}
