package com.accountservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.accountservice.dto.AccountCreationResponseDto;
import com.accountservice.dto.AccountDetailDto;
import com.accountservice.dto.AccountInquiryResponseDto;
import com.accountservice.enums.TransactionMessage;
import com.accountservice.exception.GlobalExceptionHandler;
import com.accountservice.service.AccountServiceIfc;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountServiceIfc accountService;

    @Test
    void createAccount_returnsCreatedResponse() throws Exception {
        AccountCreationResponseDto response = new AccountCreationResponseDto(10000000L, HttpStatus.CREATED.value(),
                TransactionMessage.CUSTOMER_ACCOUNT_CREATED.getDescription());

        when(accountService.createAccount(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(
                "{\"accountType\":\"C\",\"address1\":\"123 Main St\",\"address2\":\"Suite 100\",\"customerEmail\":\"jane.doe@example.com\",\"customerMobile\":\"555-0100\",\"customerName\":\"Jane Doe\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.customerNumber").value(10000000))
                .andExpect(jsonPath("$.transactionStatusCode").value(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value(TransactionMessage.CUSTOMER_ACCOUNT_CREATED.getDescription()));
    }

    @Test
    void getCustomerAccount_returnsFoundResponse() throws Exception {
        AccountDetailDto checking = new AccountDetailDto(10001L, "Checking", new BigDecimal("500.00"));
        AccountInquiryResponseDto response = new AccountInquiryResponseDto("123 Main St", "Suite 100",
                Collections.singletonList(checking), "jane.doe@example.com", "555-0100", "Jane Doe", "10000000",
                Collections.emptyList(), HttpStatus.FOUND.value(),
                TransactionMessage.CUSTOMER_ACCOUNT_FOUND.getDescription());

        when(accountService.getCustomerAccount(eq(10000000L))).thenReturn(response);

        mockMvc.perform(get("/api/v1/account/{customerNumber}", 10000000L)).andExpect(status().isFound())
                .andExpect(jsonPath("$.customerNumber").value("10000000"))
                .andExpect(jsonPath("$.customerName").value("Jane Doe"))
                .andExpect(jsonPath("$.checking[0].accountNumber").value(10001))
                .andExpect(jsonPath("$.transactionStatusCode").value(HttpStatus.FOUND.value()))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value(TransactionMessage.CUSTOMER_ACCOUNT_FOUND.getDescription()));
    }

    @Test
    void getCustomerAccount_whenCustomerNotFound_returnsUnauthorized() throws Exception {
        when(accountService.getCustomerAccount(eq(99999999L))).thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, TransactionMessage.CUSTOMER_NOT_FOUND.getDescription()));

        mockMvc.perform(get("/api/v1/account/{customerNumber}", 99999999L)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.transactionStatusCode").value(HttpStatus.UNAUTHORIZED.value()))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value(TransactionMessage.CUSTOMER_NOT_FOUND.getDescription()));
    }

    @ParameterizedTest
    @CsvSource({
            "customerEmail, Email is required field",
            "customerName, Customer name is required field",
            "customerMobile, Customer mobile is required field",
            "address1, Address1 is required field",
            "accountType, Account type is required field"
    })
    void createAccount_whenRequiredFieldMissing_returnsBadRequest(
            String fieldName, String expectedMessage) throws Exception {
        ObjectNode request = buildValidRequest();
        request.remove(fieldName);

        mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value(expectedMessage));

        verifyNoInteractions(accountService);
    }

    @Test
    void createAccount_whenEmailInvalid_returnsBadRequest() throws Exception {
        ObjectNode request = buildValidRequest();
        request.put("customerEmail", "invalid-email");

        mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Invalid email format"));

        verifyNoInteractions(accountService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"X\"", "\"Savings\"", "\"s\"", "0", "1"})
    void createAccount_whenAccountTypeInvalid_returnsBadRequest(
            String accountType) throws Exception {
        ObjectNode request = buildValidRequest();
        request.set("accountType", objectMapper.readTree(accountType));

        mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Invalid request payload"));

        verifyNoInteractions(accountService);
    }

    @ParameterizedTest
    @CsvSource({
            "customerName, 50",
            "customerMobile, 20",
            "customerEmail, 50",
            "address1, 100",
            "address2, 100"
    })
    void createAccount_whenFieldExceedsMaximumLength_returnsBadRequest(
            String fieldName, int maximumLength) throws Exception {
        ObjectNode request = buildValidRequest();
        String value = String.join("", Collections.nCopies(maximumLength + 1, "a"));

        if ("customerEmail".equals(fieldName)) {
            value = value + "@example.com";
        }

        request.put(fieldName, value);

        mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400));

        verifyNoInteractions(accountService);
    }

    @Test
    void createAccount_whenJsonMalformed_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Invalid request payload"));

        verifyNoInteractions(accountService);
    }

    @Test
    void getCustomerAccount_whenCustomerNumberInvalid_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/account/{customerNumber}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Invalid customer number"));

        verifyNoInteractions(accountService);
    }

    private ObjectNode buildValidRequest() {
        ObjectNode request = objectMapper.createObjectNode();
        request.put("accountType", "S");
        request.put("address1", "123 Main St");
        request.put("address2", "Suite 100");
        request.put("customerEmail", "jane.doe@example.com");
        request.put("customerMobile", "555-0100");
        request.put("customerName", "Jane Doe");

        return request;
    }
}
