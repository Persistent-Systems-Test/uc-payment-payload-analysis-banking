package com.cbarkinozer.onlinebankingrestapi.app.acc.controller;

import com.cbarkinozer.onlinebankingrestapi.app.acc.enums.AccErrorMessage;
import com.cbarkinozer.onlinebankingrestapi.app.acc.service.AccAccountActivityService;
import com.cbarkinozer.onlinebankingrestapi.app.acc.service.AccAccountService;
import com.cbarkinozer.onlinebankingrestapi.app.acc.service.AccMoneyTransferService;
import com.cbarkinozer.onlinebankingrestapi.app.gen.exception.GenCustomizedResponseEntityExceptionHandler;
import com.cbarkinozer.onlinebankingrestapi.app.gen.exceptions.AccessForbiddenException;
import com.cbarkinozer.onlinebankingrestapi.app.gen.exceptions.IllegalFieldException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccAccountStatementHttpStatusTest {

    private static final LocalDate START_DATE = LocalDate.of(2022, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2022, 1, 31);

    private AccAccountActivityService accAccountActivityService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        accAccountActivityService = mock(AccAccountActivityService.class);
        AccAccountController accAccountController = new AccAccountController(
                mock(AccAccountService.class), mock(AccMoneyTransferService.class), accAccountActivityService);

        mockMvc = MockMvcBuilders.standaloneSetup(accAccountController)
                .setControllerAdvice(new GenCustomizedResponseEntityExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnOk_WhenAccount_IsOwnedByCurrentCustomer() throws Exception {

        when(accAccountActivityService.getAccountStatement(1L, START_DATE, END_DATE)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/accounts/1/statement")
                        .param("startDate", "2022-01-01")
                        .param("endDate", "2022-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void shouldReturnForbidden_WhenAccount_BelongsToAnotherCustomer() throws Exception {

        when(accAccountActivityService.getAccountStatement(2L, START_DATE, END_DATE))
                .thenThrow(new AccessForbiddenException(AccErrorMessage.ACCOUNT_ACCESS_DENIED));

        mockMvc.perform(get("/api/v1/accounts/2/statement")
                        .param("startDate", "2022-01-01")
                        .param("endDate", "2022-01-31"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.messages").value(AccErrorMessage.ACCOUNT_ACCESS_DENIED.getMessage()));
    }

    @Test
    void shouldReturnBadRequest_WhenAccount_DoesNotExist() throws Exception {

        when(accAccountActivityService.getAccountStatement(9L, START_DATE, END_DATE))
                .thenThrow(new IllegalFieldException(AccErrorMessage.ACCOUNT_NOT_FOUND));

        mockMvc.perform(get("/api/v1/accounts/9/statement")
                        .param("startDate", "2022-01-01")
                        .param("endDate", "2022-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages").value(AccErrorMessage.ACCOUNT_NOT_FOUND.getMessage()));
    }
}
