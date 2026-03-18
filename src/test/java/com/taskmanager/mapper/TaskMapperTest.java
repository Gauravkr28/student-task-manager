package com.taskmanager.mapper;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private TaskMapper taskMapper;

    @BeforeEach
    void setUp() {
        taskMapper = new TaskMapper();
    }

    // toDTO

    @Test
    @DisplayName("toDTO: should map task fields and student details")
    void toDTO_shouldMapFields() {
        Task task = new Task();
        task.setTaskId(10L);
        task.setTitle("Title");
        task.setDescription("Desc");
        task.setDueDate(LocalDate.now().plusDays(2));
        task.setStudentId(5L);
        task.setStatus(TaskStatus.PENDING);

        Student student = new Student();
        student.setStudentId(5L);
        student.setStudentName("Alice");
        student.setStudentEmailId("alice@example.com");

        TaskResponseDTO dto = taskMapper.toDTO(task, student);

        assertThat(dto).isNotNull();
        assertThat(dto.getTaskId()).isEqualTo(10L);
        assertThat(dto.getTitle()).isEqualTo("Title");
        assertThat(dto.getDescription()).isEqualTo("Desc");
        assertThat(dto.getDueDate()).isEqualTo(task.getDueDate());
        assertThat(dto.getStudentId()).isEqualTo(5L);
        assertThat(dto.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(dto.getStudentName()).isEqualTo("Alice");
        assertThat(dto.getStudentEmailId()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("toDTO: null task should return null")
    void toDTO_nullTask_returnsNull() {
        Student student = new Student();
        student.setStudentId(1L);
        student.setStudentName("X");
        student.setStudentEmailId("x@example.com");

        assertThat(taskMapper.toDTO(null, student)).isNull();
    }

    // toEntity

    @Test
    @DisplayName("toEntity: should map request fields to Task entity")
    void toEntity_shouldMapFields() {
        TaskRequestDTO req = new TaskRequestDTO();
        req.setTitle("T");
        req.setDescription("D");
        req.setDueDate(LocalDate.now());
        req.setStudentId(7L);

        Task task = taskMapper.toEntity(req);

        assertThat(task).isNotNull();
        assertThat(task.getTitle()).isEqualTo("T");
        assertThat(task.getDescription()).isEqualTo("D");
        assertThat(task.getDueDate()).isEqualTo(req.getDueDate());
        assertThat(task.getStudentId()).isEqualTo(7L);
    }

    @Test
    @DisplayName("toEntity: null input should return null")
    void toEntity_nullInput_returnsNull() {
        assertThat(taskMapper.toEntity(null)).isNull();
    }

    @Test
    @DisplayName("toEntity: should not set id/status/dates (mapper only copies request)")
    void toEntity_shouldNotSetIdStatusDates() {
        TaskRequestDTO req = new TaskRequestDTO();
        req.setTitle("T");
        req.setDescription("D");
        req.setDueDate(LocalDate.now().plusDays(1));
        req.setStudentId(12L);

        Task task = taskMapper.toEntity(req);

        assertThat(task.getTaskId()).isNull();
        assertThat(task.getStatus()).isNull();
        assertThat(task.getCreatedOn()).isNull();
        assertThat(task.getUpdatedOn()).isNull();
    }
}