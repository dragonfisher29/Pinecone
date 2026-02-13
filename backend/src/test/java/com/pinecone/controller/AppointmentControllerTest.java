package com.pinecone.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pinecone.entity.Appointment;
import com.pinecone.entity.User;
import com.pinecone.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockBean
    private AppointmentService appointmentService;

    private User testUser;
    private Appointment testAppointment1;
    private Appointment testAppointment2;
    private List<Appointment> testAppointments;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testUser = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testAppointment1 = Appointment.builder()
                .id(1L)
                .user(testUser)
                .appointmentDate(LocalDateTime.now().plusDays(3))
                .reason("Sexual health checkup")
                .status(Appointment.AppointmentStatus.SCHEDULED)
                .notes("First appointment")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testAppointment2 = Appointment.builder()
                .id(2L)
                .user(testUser)
                .appointmentDate(LocalDateTime.now().plusDays(7))
                .reason("Follow-up consultation")
                .status(Appointment.AppointmentStatus.CONFIRMED)
                .notes("Second appointment")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testAppointments = Arrays.asList(testAppointment1, testAppointment2);
    }

    @Test
    void testGetAllAppointments_ShouldReturnListOfAppointments() throws Exception {
        when(appointmentService.getAllAppointments()).thenReturn(testAppointments);

        mockMvc.perform(get("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].reason").value("Sexual health checkup"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].reason").value("Follow-up consultation"));

        verify(appointmentService, times(1)).getAllAppointments();
    }

    @Test
    void testGetAppointmentById_WhenAppointmentExists_ShouldReturnAppointment() throws Exception {
        when(appointmentService.getAppointmentById(1L)).thenReturn(Optional.of(testAppointment1));

        mockMvc.perform(get("/api/appointments/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.reason").value("Sexual health checkup"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        verify(appointmentService, times(1)).getAppointmentById(1L);
    }

    @Test
    void testGetAppointmentById_WhenAppointmentNotExists_ShouldReturn404() throws Exception {
        when(appointmentService.getAppointmentById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/appointments/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(appointmentService, times(1)).getAppointmentById(999L);
    }

    @Test
    void testGetAppointmentsByUserId_ShouldReturnUserAppointments() throws Exception {
        when(appointmentService.getAppointmentsByUserId(1L)).thenReturn(testAppointments);

        mockMvc.perform(get("/api/appointments/user/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));

        verify(appointmentService, times(1)).getAppointmentsByUserId(1L);
    }

    @Test
    void testGetAppointmentsByStatus_ShouldReturnAppointmentsWithSpecificStatus() throws Exception {
        List<Appointment> scheduledAppointments = Arrays.asList(testAppointment1);
        when(appointmentService.getAppointmentsByStatus(Appointment.AppointmentStatus.SCHEDULED))
                .thenReturn(scheduledAppointments);

        mockMvc.perform(get("/api/appointments/status/SCHEDULED")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("SCHEDULED"));

        verify(appointmentService, times(1)).getAppointmentsByStatus(Appointment.AppointmentStatus.SCHEDULED);
    }

    @Test
    void testCreateAppointment_WithValidData_ShouldReturnCreatedAppointment() throws Exception {
        Appointment newAppointment = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(5))
                .reason("Regular checkup")
                .status(Appointment.AppointmentStatus.SCHEDULED)
                .notes("New appointment")
                .build();

        Appointment createdAppointment = Appointment.builder()
                .id(3L)
                .user(testUser)
                .appointmentDate(LocalDateTime.now().plusDays(5))
                .reason("Regular checkup")
                .status(Appointment.AppointmentStatus.SCHEDULED)
                .notes("New appointment")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(appointmentService.createAppointment(eq(1L), any(Appointment.class))).thenReturn(createdAppointment);

        mockMvc.perform(post("/api/appointments/user/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newAppointment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.reason").value("Regular checkup"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        verify(appointmentService, times(1)).createAppointment(eq(1L), any(Appointment.class));
    }

    @Test
    void testCreateAppointment_WithInvalidUserId_ShouldReturnBadRequest() throws Exception {
        Appointment newAppointment = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(5))
                .reason("Regular checkup")
                .status(Appointment.AppointmentStatus.SCHEDULED)
                .build();

        when(appointmentService.createAppointment(eq(999L), any(Appointment.class)))
                .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(post("/api/appointments/user/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newAppointment)))
                .andExpect(status().isBadRequest());

        verify(appointmentService, times(1)).createAppointment(eq(999L), any(Appointment.class));
    }

    @Test
    void testUpdateAppointment_WhenAppointmentExists_ShouldReturnUpdatedAppointment() throws Exception {
        Appointment updatedData = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(4))
                .reason("Updated checkup")
                .status(Appointment.AppointmentStatus.CONFIRMED)
                .notes("Updated notes")
                .build();

        Appointment updatedAppointment = Appointment.builder()
                .id(1L)
                .user(testUser)
                .appointmentDate(LocalDateTime.now().plusDays(4))
                .reason("Updated checkup")
                .status(Appointment.AppointmentStatus.CONFIRMED)
                .notes("Updated notes")
                .createdAt(testAppointment1.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(appointmentService.updateAppointment(eq(1L), any(Appointment.class))).thenReturn(updatedAppointment);

        mockMvc.perform(put("/api/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.reason").value("Updated checkup"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(appointmentService, times(1)).updateAppointment(eq(1L), any(Appointment.class));
    }

    @Test
    void testUpdateAppointment_WhenAppointmentNotExists_ShouldReturn404() throws Exception {
        Appointment updatedData = Appointment.builder()
                .appointmentDate(LocalDateTime.now().plusDays(4))
                .reason("Updated checkup")
                .status(Appointment.AppointmentStatus.CONFIRMED)
                .build();

        when(appointmentService.updateAppointment(eq(999L), any(Appointment.class)))
                .thenThrow(new IllegalArgumentException("Appointment not found"));

        mockMvc.perform(put("/api/appointments/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedData)))
                .andExpect(status().isNotFound());

        verify(appointmentService, times(1)).updateAppointment(eq(999L), any(Appointment.class));
    }

    @Test
    void testDeleteAppointment_WhenAppointmentExists_ShouldReturnNoContent() throws Exception {
        doNothing().when(appointmentService).deleteAppointment(1L);

        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isNoContent());

        verify(appointmentService, times(1)).deleteAppointment(1L);
    }

    @Test
    void testDeleteAppointment_WhenAppointmentNotExists_ShouldReturn404() throws Exception {
        doThrow(new IllegalArgumentException("Appointment not found"))
                .when(appointmentService).deleteAppointment(999L);

        mockMvc.perform(delete("/api/appointments/999"))
                .andExpect(status().isNotFound());

        verify(appointmentService, times(1)).deleteAppointment(999L);
    }

    @Test
    void testGetAppointmentsByStatus_WithDifferentStatuses() throws Exception {
        List<Appointment> confirmedAppointments = Arrays.asList(testAppointment2);
        when(appointmentService.getAppointmentsByStatus(Appointment.AppointmentStatus.CONFIRMED))
                .thenReturn(confirmedAppointments);

        mockMvc.perform(get("/api/appointments/status/CONFIRMED")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));

        verify(appointmentService, times(1)).getAppointmentsByStatus(Appointment.AppointmentStatus.CONFIRMED);
    }
}
