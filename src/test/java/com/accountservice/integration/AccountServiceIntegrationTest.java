package com.accountservice.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.accountservice.dto.AccountCreationRequestDto;
import com.accountservice.entity.AccountVo;
import com.accountservice.enums.AccountType;
import com.accountservice.repository.AccountRepositoryIfc;
import com.accountservice.repository.CustomerRepositoryIfc;
import com.accountservice.service.AccountServiceIfc;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@SpringBootTest
@AutoConfigureMockMvc
class AccountServiceIntegrationTest {

    @Autowired
    private AccountRepositoryIfc accountRepository;

    @Autowired
    private AccountServiceIfc accountService;

    @Autowired
    private CustomerRepositoryIfc customerRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @ParameterizedTest
    @CsvSource({
            "S, savings, Savings, checking",
            "C, checking, Checking, savings"
    })
    void createAndRetrieveAccount_returnsPersistedCustomerAndAccount(
            String accountType, String collectionName, String accountDescription,
            String excludedCollection) throws Exception {
        ObjectNode request = objectMapper.createObjectNode();
        request.put("accountType", accountType);
        request.put("address1", "123 Main St");
        request.put("customerEmail", "jane.doe@example.com");
        request.put("customerMobile", "09081234567");
        request.put("customerName", "Jane Doe");

        MvcResult result = mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerNumber").isNumber())
                .andExpect(jsonPath("$.transactionStatusCode").value(201))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Customer account created"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Long customerNumber = objectMapper.readTree(response)
                .get("customerNumber").asLong();

        List<AccountVo> accounts = accountRepository
                .findByCustomerCustomerNumber(customerNumber);

        assertEquals(true, customerRepository.existsById(customerNumber));
        assertEquals(1, accounts.size());
        assertEquals(AccountType.valueOf(accountType), accounts.get(0).getAccountType());
        assertEquals(new BigDecimal("500.00"), accounts.get(0).getAvailableBalance());

        mockMvc.perform(get("/api/v1/account/{customerNumber}", customerNumber))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.customerNumber").value(customerNumber.toString()))
                .andExpect(jsonPath("$.customerName").value("Jane Doe"))
                .andExpect(jsonPath("$.customerMobile").value("09081234567"))
                .andExpect(jsonPath("$.customerEmail").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.address1").value("123 Main St"))
                .andExpect(jsonPath("$." + collectionName).isArray())
                .andExpect(jsonPath("$." + collectionName + "[0].accountNumber").isNumber())
                .andExpect(jsonPath("$." + collectionName + "[0].accountType")
                        .value(accountDescription))
                .andExpect(jsonPath("$." + collectionName + "[0].availableBalance")
                        .value(500.00))
                .andExpect(jsonPath("$." + excludedCollection).doesNotExist())
                .andExpect(jsonPath("$.transactionStatusCode").value(302))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Customer Account found"));
    }

    @Test
    void getCustomerAccount_whenCustomerMissing_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/account/{customerNumber}", 99999999L))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.transactionStatusCode").value(401))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Customer not found"));
    }

    @Test
    void createAccount_whenAccountPersistenceFails_rollsBackCustomer() {
        long initialCustomerCount = customerRepository.count();
        long initialAccountCount = accountRepository.count();

        AccountCreationRequestDto request = new AccountCreationRequestDto();
        request.setAddress1("123 Main St");
        request.setCustomerEmail("jane.doe@example.com");
        request.setCustomerMobile("09081234567");
        request.setCustomerName("Jane Doe");

        assertThrows(DataIntegrityViolationException.class,
                () -> accountService.createAccount(request));

        assertEquals(initialCustomerCount, customerRepository.count());
        assertEquals(initialAccountCount, accountRepository.count());
    }
}
