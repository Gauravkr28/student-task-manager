package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest spins up only the web layer — no DB, no full Spring context.
// The controller class name is lowercase ('studentController') so we reference
// it explicitly. Consider renaming it to 'StudentController' per Java convention.
@WebMvcTest(studentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // MockBean replaces the real StudentService bean in the application context
    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/student";

    // ------------------------------------------------------------------ //
    //  POST /api/student
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("POST /api/student: valid request should return 201 CREATED")
    void createStudent_validInput_returns201() throws Exception {
        StudentRequestDTO request = buildRequest("Alice", "alice@example.com");
        StudentResponseDTO response = buildResponse(1001L, "Alice", "alice@example.com");

        when(studentService.createStudent(any(StudentRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1001L))
                .andExpect(jsonPath("$.studentName").value("Alice"))
                .andExpect(jsonPath("$.studentEmailId").value("alice@example.com"));

        verify(studentService, times(1)).createStudent(any(StudentRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/student: invalid email should return 400 BAD REQUEST")
    void createStudent_invalidEmail_returns400() throws Exception {
        StudentRequestDTO request = buildRequest("Alice", "not-an-email");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        // Service should never be called when validation fails
        verify(studentService, never()).createStudent(any());
    }

    @Test
    @DisplayName("POST /api/student: blank email should return 400 BAD REQUEST")
    void createStudent_blankEmail_returns400() throws Exception {
        StudentRequestDTO request = buildRequest("Alice", "");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).createStudent(any());
    }

    @Test
    @DisplayName("POST /api/student: missing body should return 400 BAD REQUEST")
    void createStudent_missingBody_returns400() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------ //
    //  GET /api/student
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("GET /api/student: no param should return all students with 200 OK")
    void getStudents_noParam_returnsAll() throws Exception {
        List<StudentResponseDTO> responses = List.of(
                buildResponse(1001L, "Alice", "alice@example.com"),
                buildResponse(1002L, "Bob",   "bob@example.com")
        );
        when(studentService.getAllStudents(null)).thenReturn(responses);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].studentName").value("Alice"))
                .andExpect(jsonPath("$[1].studentName").value("Bob"));

        verify(studentService, times(1)).getAllStudents(null);
    }

    @Test
    @DisplayName("GET /api/student?studentId=1001: should return filtered student")
    void getStudents_withStudentId_returnsFiltered() throws Exception {
        List<StudentResponseDTO> responses = List.of(
                buildResponse(1001L, "Alice", "alice@example.com")
        );
        when(studentService.getAllStudents(1001L)).thenReturn(responses);

        mockMvc.perform(get(BASE_URL).param("studentId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentId").value(1001L));

        verify(studentService, times(1)).getAllStudents(1001L);
    }

    @Test
    @DisplayName("GET /api/student: empty list should return 200 OK with empty array")
    void getStudents_emptyList_returns200WithEmptyArray() throws Exception {
        when(studentService.getAllStudents(null)).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/student?studentId=9999: unknown ID should return empty array")
    void getStudents_unknownId_returnsEmpty() throws Exception {
        when(studentService.getAllStudents(9999L)).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL).param("studentId", "9999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private StudentRequestDTO buildRequest(String name, String email) {
        StudentRequestDTO dto = new StudentRequestDTO();
        dto.setStudentName(name);
        dto.setStudentEmailId(email);
        return dto;
    }

    private StudentResponseDTO buildResponse(Long id, String name, String email) {
        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setStudentId(id);
        dto.setStudentName(name);
        dto.setStudentEmailId(email);
        return dto;
    }
}