package com.accountservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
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

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

	private static final BigDecimal INITIAL_BALANCE = new BigDecimal("500.00");
	private static final Long CUSTOMER_NUMBER = 10000000L;

	@Mock
	private AccountRepositoryIfc accountRepository;

	@Mock
	private CustomerRepositoryIfc customerRepository;

	private AccountServiceImpl accountService;

	@BeforeEach
	void setUp() {
		accountService = new AccountServiceImpl(accountRepository, customerRepository, INITIAL_BALANCE);
	}

	@Test
	void createAccount_savesCustomerAndAccount_andReturnsCreatedResponse() {
		AccountCreationRequestDto request = buildCreationRequest(AccountType.C);
		CustomerVo savedCustomer = buildCustomer(CUSTOMER_NUMBER);

		when(customerRepository.save(any(CustomerVo.class))).thenReturn(savedCustomer);
		when(accountRepository.save(any(AccountVo.class))).thenAnswer(invocation -> invocation.getArgument(0));

		AccountCreationResponseDto response = accountService.createAccount(request);

		assertEquals(CUSTOMER_NUMBER, response.getCustomerNumber());
		assertEquals(HttpStatus.CREATED.value(), response.getTransactionStatusCode());
		assertEquals(TransactionMessage.CUSTOMER_ACCOUNT_CREATED.getDescription(),
				response.getTransactionStatusDescription());

		ArgumentCaptor<CustomerVo> customerCaptor = ArgumentCaptor.forClass(CustomerVo.class);
		verify(customerRepository).save(customerCaptor.capture());
		CustomerVo capturedCustomer = customerCaptor.getValue();
		assertEquals(request.getAddress1(), capturedCustomer.getAddress1());
		assertEquals(request.getAddress2(), capturedCustomer.getAddress2());
		assertEquals(request.getCustomerEmail(), capturedCustomer.getCustomerEmail());
		assertEquals(request.getCustomerMobile(), capturedCustomer.getCustomerMobile());
		assertEquals(request.getCustomerName(), capturedCustomer.getCustomerName());

		ArgumentCaptor<AccountVo> accountCaptor = ArgumentCaptor.forClass(AccountVo.class);
		verify(accountRepository).save(accountCaptor.capture());
		AccountVo capturedAccount = accountCaptor.getValue();
		assertEquals(AccountType.C, capturedAccount.getAccountType());
		assertEquals(INITIAL_BALANCE, capturedAccount.getAvailableBalance());
		assertEquals(savedCustomer, capturedAccount.getCustomer());
	}

	@Test
	void getCustomerAccount_whenCustomerMissing_throwsUnauthorized() {
		when(customerRepository.findById(CUSTOMER_NUMBER)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> accountService.getCustomerAccount(CUSTOMER_NUMBER));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
		assertEquals(TransactionMessage.CUSTOMER_NOT_FOUND.getDescription(), exception.getReason());
	}

	@Test
	void getCustomerAccount_splitsCheckingAndSavingsAccounts() {
		CustomerVo customer = buildCustomer(CUSTOMER_NUMBER);
		AccountVo checkingAccount = buildAccount(10001L, AccountType.C, new BigDecimal("500.00"), customer);
		AccountVo savingsAccount = buildAccount(10002L, AccountType.S, new BigDecimal("750.00"), customer);

		when(customerRepository.findById(CUSTOMER_NUMBER)).thenReturn(Optional.of(customer));
		when(accountRepository.findByCustomerCustomerNumber(CUSTOMER_NUMBER))
				.thenReturn(Arrays.asList(checkingAccount, savingsAccount));

		AccountInquiryResponseDto response = accountService.getCustomerAccount(CUSTOMER_NUMBER);

		assertEquals(customer.getAddress1(), response.getAddress1());
		assertEquals(customer.getAddress2(), response.getAddress2());
		assertEquals(customer.getCustomerEmail(), response.getCustomerEmail());
		assertEquals(customer.getCustomerMobile(), response.getCustomerMobile());
		assertEquals(customer.getCustomerName(), response.getCustomerName());
		assertEquals(CUSTOMER_NUMBER.toString(), response.getCustomerNumber());
		assertEquals(HttpStatus.FOUND.value(), response.getTransactionStatusCode());
		assertEquals(TransactionMessage.CUSTOMER_ACCOUNT_FOUND.getDescription(),
				response.getTransactionStatusDescription());

		assertEquals(1, response.getChecking().size());
		AccountDetailDto checkingDetail = response.getChecking().get(0);
		assertEquals(10001L, checkingDetail.getAccountNumber());
		assertEquals(AccountType.C.getDescription(), checkingDetail.getAccountType());
		assertEquals(new BigDecimal("500.00"), checkingDetail.getAvailableBalance());

		assertEquals(1, response.getSavings().size());
		AccountDetailDto savingsDetail = response.getSavings().get(0);
		assertEquals(10002L, savingsDetail.getAccountNumber());
		assertEquals(AccountType.S.getDescription(), savingsDetail.getAccountType());
		assertEquals(new BigDecimal("750.00"), savingsDetail.getAvailableBalance());
	}

	@Test
	void getCustomerAccount_whenNoAccounts_returnsEmptyLists() {
		CustomerVo customer = buildCustomer(CUSTOMER_NUMBER);

		when(customerRepository.findById(CUSTOMER_NUMBER)).thenReturn(Optional.of(customer));
		when(accountRepository.findByCustomerCustomerNumber(CUSTOMER_NUMBER)).thenReturn(Collections.emptyList());

		AccountInquiryResponseDto response = accountService.getCustomerAccount(CUSTOMER_NUMBER);

		assertTrue(response.getChecking().isEmpty());
		assertTrue(response.getSavings().isEmpty());
		assertEquals(HttpStatus.FOUND.value(), response.getTransactionStatusCode());
	}

	private AccountCreationRequestDto buildCreationRequest(AccountType accountType) {
		AccountCreationRequestDto request = new AccountCreationRequestDto();
		request.setAccountType(accountType);
		request.setAddress1("123 Main St");
		request.setAddress2("Suite 100");
		request.setCustomerEmail("jane.doe@example.com");
		request.setCustomerMobile("555-0100");
		request.setCustomerName("Jane Doe");
		return request;
	}

	private CustomerVo buildCustomer(Long customerNumber) {
		CustomerVo customer = new CustomerVo();
		customer.setAddress1("123 Main St");
		customer.setAddress2("Suite 100");
		customer.setCustomerEmail("jane.doe@example.com");
		customer.setCustomerMobile("555-0100");
		customer.setCustomerName("Jane Doe");
		ReflectionTestUtils.setField(customer, "customerNumber", customerNumber);
		return customer;
	}

	private AccountVo buildAccount(Long accountNumber, AccountType accountType, BigDecimal balance,
			CustomerVo customer) {
		AccountVo account = new AccountVo();
		account.setAccountType(accountType);
		account.setAvailableBalance(balance);
		account.setCustomer(customer);
		ReflectionTestUtils.setField(account, "accountNumber", accountNumber);
		return account;
	}
}
