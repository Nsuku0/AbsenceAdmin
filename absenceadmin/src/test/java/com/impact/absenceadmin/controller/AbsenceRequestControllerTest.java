package com.impact.absenceadmin.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.dto.CreateAbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceRequestService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AbsenceRequestController.class)
class AbsenceRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AbsenceRequestService absenceRequestService;

    @MockBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "testuser")
    void getMyRequests_ReturnsList() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        AbsenceRequest request = new AbsenceRequest();
        request.setId(1L);
        request.setUser(user);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(absenceRequestService.getRequestsByUser(user)).thenReturn(List.of(request));

        mockMvc.perform(get("/api/absence/my-requests"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "nouser")
    void getMyRequests_UserNotFound() throws Exception {
        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/absence/my-requests"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser")
    void getMyRequestsByStatus_ReturnsList() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        AbsenceRequestDTO dto = new AbsenceRequestDTO(1L, "testuser", LocalDate.now(), LocalDate.now(), 1, AbsenceRequest.Status.PENDING, null, null, null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(absenceRequestService.getRequestsByUserAndStatus(eq(user), any())).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/absence/my-requests/status/PENDING"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testuser")
    void createRequest_ReturnsOk() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        CreateAbsenceRequestDTO dto = new CreateAbsenceRequestDTO();
        AbsenceRequest request = new AbsenceRequest();
        request.setId(1L);
        request.setUser(user);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(absenceRequestService.createRequest(any(), any(), any())).thenReturn(request);

        String json = """
            {
                "startDate": "2025-09-01",
                "endDate": "2025-09-05"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "nouser")
    void createRequest_UserNotFound() throws Exception {
        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

        String json = """
            {
                "startDate": "2025-09-01",
                "endDate": "2025-09-05"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void createRequest_EndDateBeforeStartDate_ReturnsBadRequest() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        // Simulate service throwing exception for invalid dates
        when(absenceRequestService.createRequest(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("End date cannot be earlier than start date"));

        String json = """
            {
                "startDate": "2025-09-10",
                "endDate": "2025-09-01"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void createRequest_OverlappingRequest_ReturnsBadRequest() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        // Simulate service throwing exception for overlapping
        when(absenceRequestService.createRequest(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Leave request overlaps with existing leave dates"));

        String json = """
            {
                "startDate": "2025-09-01",
                "endDate": "2025-09-05"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void createRequest_ExceedsLeaveBalance_ReturnsBadRequest() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        // Simulate service throwing exception for exceeding balance
        when(absenceRequestService.createRequest(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Insufficient leave balance"));

        String json = """
            {
                "startDate": "2025-09-01",
                "endDate": "2025-12-31"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void createRequest_MissingFields_ReturnsBadRequest() throws Exception {
        User user = new User();
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        String json = """
            {
                "startDate": "2025-09-01"
            }
            """;

        mockMvc.perform(post("/api/absence/request")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMyRequests_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/absence/my-requests"))
                .andExpect(status().isUnauthorized());
    }
}
