package com.impact.absenceadmin.controller;

import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.security.CustomUserDetails;
import com.impact.absenceadmin.service.AbsenceRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(ManagerAbsenceController.class)
class ManagerAbsenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AbsenceRequestService absenceRequestService;

    @MockBean
    private UserRepository userRepository;

    // Mock CustomUserDetails for authentication principal
    static class CustomUserDetailsStub extends org.springframework.security.core.userdetails.User {
        private final User user;
        public CustomUserDetailsStub(User user) {
            super(user.getUsername(), "password", List.of());
            this.user = user;
        }
        public User getUser() { return user; }
    }

    @Test
    @WithMockUser(username = "manager")
    void getAll_ReturnsList() throws Exception {
        when(absenceRequestService.getAllRequests()).thenReturn(List.of());
        mockMvc.perform(get("/api/manager/absence"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager")
    void getByUser_UserFound_ReturnsRequests() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("employee");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(absenceRequestService.getRequestsByUser(user)).thenReturn(List.of());

        mockMvc.perform(get("/api/manager/absence/user/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager")
    void getByUser_UserNotFound_ReturnsNotFound() throws Exception {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/manager/absence/user/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "manager")
    void getRequestsByStatus_ReturnsList() throws Exception {
        when(absenceRequestService.getRequestsByStatus(AbsenceRequest.Status.PENDING)).thenReturn(List.of());
        mockMvc.perform(get("/api/manager/absence/status/PENDING"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager")
    void updateStatus_RequestNotFound_ReturnsNotFound() throws Exception {
        User manager = new User();
        manager.setUsername("manager");
        manager.setRole(User.Role.MANAGER);
        CustomUserDetails principal = new CustomUserDetails(manager);

        when(absenceRequestService.getRequestById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/manager/absence/1/status")
                .param("status", "APPROVED")
                .with(user(principal))
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "manager")
    void updateStatus_AlreadyActioned_ReturnsBadRequest() throws Exception {
        User manager = new User();
        manager.setUsername("manager");
        manager.setRole(User.Role.MANAGER);
        CustomUserDetails principal = new CustomUserDetails(manager);

        AbsenceRequest request = new AbsenceRequest();
        request.setStatus(AbsenceRequest.Status.APPROVED);
        when(absenceRequestService.getRequestById(1L)).thenReturn(Optional.of(request));

        mockMvc.perform(patch("/api/manager/absence/1/status")
                .param("status", "REJECTED")
                .with(user(principal))
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "manager")
    void updateStatus_Success_ReturnsOk() throws Exception {
        User manager = new User();
        manager.setUsername("manager");
        manager.setRole(User.Role.MANAGER);
        CustomUserDetails principal = new CustomUserDetails(manager);

        AbsenceRequest request = new AbsenceRequest();
        request.setStatus(AbsenceRequest.Status.PENDING);
        when(absenceRequestService.getRequestById(1L)).thenReturn(Optional.of(request));

        AbsenceRequest updated = new AbsenceRequest();
        updated.setId(1L);
        updated.setUser(manager);
        updated.setStartDate(LocalDate.now());
        updated.setEndDate(LocalDate.now());
        updated.setDaysRequested(1);
        updated.setStatus(AbsenceRequest.Status.APPROVED);
        updated.setCreatedAt(LocalDate.now().atStartOfDay());
        updated.setUpdatedAt(LocalDate.now().atStartOfDay());
        updated.setResolvedBy(manager);

        when(absenceRequestService.updateRequestStatus(eq(1L), eq(AbsenceRequest.Status.APPROVED), eq(manager)))
                .thenReturn(updated);

        mockMvc.perform(patch("/api/manager/absence/1/status")
                .param("status", "APPROVED")
                .with(user(principal))
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager")
    void getOverlappingRequestsAcrossUsers_ReturnsOk() throws Exception {
        when(absenceRequestService.getOverlappingRequestsAcrossUsers()).thenReturn(List.of());
        mockMvc.perform(get("/api/manager/absence/overlapping"))
                .andExpect(status().isOk());
    }

    // Edge case: Invalid status value
    @Test
    @WithMockUser(username = "manager")
    void getRequestsByStatus_InvalidStatus_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/manager/absence/status/INVALID"))
                .andExpect(status().isBadRequest());
    }

    // Edge case: Unauthorized access
    @Test
    void getAll_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/manager/absence"))
                .andExpect(status().isUnauthorized());
    }

}
