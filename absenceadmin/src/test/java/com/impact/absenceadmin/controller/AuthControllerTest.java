package com.impact.absenceadmin.controller;

import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceBalanceService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private AbsenceBalanceService absenceBalanceService;

    @Test
    void register_Success() throws Exception {
        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String json = """
            {
                "username": "newuser",
                "password": "password123",
                "role": "EMPLOYEE"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .with(csrf()) // Add CSRF protection
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));

        verify(absenceBalanceService).initializeLeaveBalance(any(User.class));
    }

    @Test
    void register_UsernameAlreadyExists_ReturnsBadRequest() throws Exception {
        User existing = new User();
        existing.setUsername("existinguser");
        when(userRepository.findByUsername("existinguser")).thenReturn(Optional.of(existing));

        String json = """
            {
                "username": "existinguser",
                "password": "password123",
                "role": "EMPLOYEE"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Username already exists"));
    }

    @Test
    void register_MissingUsername_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "password": "password123",
                "role": "EMPLOYEE"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_MissingPassword_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "username": "user2",
                "role": "EMPLOYEE"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_MissingRole_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "username": "user3",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_InvalidRole_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "username": "user4",
                "password": "password123",
                "role": "INVALID_ROLE"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_MalformedJson_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "username": "user5",
                "password": "password123",
                "role": "EMPLOYEE"
            """;

        mockMvc.perform(post("/api/auth/register")
                .with(csrf()) // Add CSRF protection
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }
}