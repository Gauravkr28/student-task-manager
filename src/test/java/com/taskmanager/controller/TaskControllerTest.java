package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(taskController.class)  // match your actual controller name
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/task";

    @Test
    @DisplayName("POST /api/task: valid request returns 201 CREATED")
    void createTask_validRequest_returns201() throws Exception {
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Test Task");
        request.setDescription("Testing");
        request.setDueDate(LocalDate.now().plusDays(1));
        request.setStudentId(1L);

        TaskResponseDTO response = new TaskResponseDTO();
        response.setTaskId(1L);
        response.setTitle("Test Task");
        response.setStatus(TaskStatus.PENDING);
        response.setStudentId(1L);

        when(taskService.createTask(any(TaskRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskId").value(1L))
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(taskService).createTask(any(TaskRequestDTO.class));
    }
}