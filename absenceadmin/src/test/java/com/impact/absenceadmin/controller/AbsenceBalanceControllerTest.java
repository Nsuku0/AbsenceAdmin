package com.impact.absenceadmin.controller;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceBalanceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AbsenceBalanceController.class)
class AbsenceBalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AbsenceBalanceService absenceBalanceService;

    @MockBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "testuser")
    void getMyBalance_ReturnsBalance() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        AbsenceBalance balance = new AbsenceBalance();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(absenceBalanceService.getLeaveBalance(user)).thenReturn(balance);

        mockMvc.perform(get("/api/absence-balance/"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(username = "nouser")
    void getMyBalance_UserNotFound() throws Exception {
        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/absence-balance/"))
                        .andExpect(status().isNotFound());
            }
        }
