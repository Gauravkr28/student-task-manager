package com.taskmanager.service;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.repository.StudentRepository;
import com.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private StudentRepository studentRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, studentRepository);
    }

    // ------------------------------------------------------------------ //
    //  createTask()
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("createTask: future dueDate -> status = PENDING and DTO mapped")
    void createTask_futureDueDate_setsPendingAndReturnsDto() {
        // Arrange
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Test Task");
        request.setDescription("Testing");
        request.setDueDate(LocalDate.now().plusDays(1));
        request.setStudentId(1L);

        Student student = buildStudent(1L, "Alice", "alice@example.com");

        Task saved = buildTask(10L, request.getTitle(), request.getDescription(),
                request.getDueDate(), TaskStatus.PENDING, request.getStudentId());

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(taskRepository.save(any(Task.class))).thenReturn(saved);

        // Act
        TaskResponseDTO response = taskService.createTask(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getTaskId()).isEqualTo(10L);
        assertThat(response.getTitle()).isEqualTo("Test Task");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(response.getStudentId()).isEqualTo(1L);
        assertThat(response.getStudentName()).isEqualTo("Alice");
        assertThat(response.getStudentEmailId()).isEqualTo("alice@example.com");

        verify(studentRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("createTask: past dueDate -> status = EXPIRED")
    void createTask_pastDueDate_setsExpired() {
        // Arrange
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Old Task");
        request.setDescription("Past due");
        request.setDueDate(LocalDate.now().minusDays(1));
        request.setStudentId(2L);

        Student student = buildStudent(2L, "Bob", "bob@example.com");

        Task saved = buildTask(20L, request.getTitle(), request.getDescription(),
                request.getDueDate(), TaskStatus.EXPIRED, request.getStudentId());

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));
        when(taskRepository.save(any(Task.class))).thenReturn(saved);

        // Act
        TaskResponseDTO response = taskService.createTask(request);

        // Assert
        assertThat(response.getStatus()).isEqualTo(TaskStatus.EXPIRED);
    }

    @Test
    @DisplayName("createTask: unknown studentId should throw RuntimeException")
    void createTask_unknownStudent_throwsException() {
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("No Student");
        request.setDescription("Should fail");
        request.setDueDate(LocalDate.now().plusDays(1));
        request.setStudentId(999L);

        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.createTask(request));
        verify(taskRepository, never()).save(any());
    }

    // ------------------------------------------------------------------ //
    //  getTaskByTaskId()
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getTaskByTaskId: happy path returns mapped DTO")
    void getTaskByTaskId_returnsDto() {
        // Arrange
        Task task = buildTask(1L, "Task1", "Desc", LocalDate.now().plusDays(2),
                TaskStatus.PENDING, 5L);
        Student student = buildStudent(5L, "Carol", "carol@example.com");

        when(taskRepository.findByTaskId(1L)).thenReturn(Optional.of(task));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        // Act
        TaskResponseDTO result = taskService.getTaskByTaskId(1L);

        // Assert
        assertThat(result.getTaskId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Task1");
        assertThat(result.getStudentName()).isEqualTo("Carol");
    }

    @Test
    @DisplayName("getTaskByTaskId: unknown task should throw RuntimeException")
    void getTaskByTaskId_unknownTask_throwsException() {
        when(taskRepository.findByTaskId(123L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.getTaskByTaskId(123L));
    }

    // ------------------------------------------------------------------ //
    //  getAllTasks()
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getAllTasks: both studentId and status -> calls findByStudentIdAndStatus")
    void getAllTasks_withStudentIdAndStatus_filtersCorrectly() {
        Task t1 = buildTask(1L, "T1", "D1", LocalDate.now(), TaskStatus.PENDING, 1L);
        Task t2 = buildTask(2L, "T2", "D2", LocalDate.now(), TaskStatus.PENDING, 1L);

        when(taskRepository.findByStudentIdAndStatus(1L, TaskStatus.PENDING))
                .thenReturn(List.of(t1, t2));
        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(buildStudent(1L, "Alice", "alice@example.com")));

        List<TaskResponseDTO> result = taskService.getAllTasks(1L, TaskStatus.PENDING);

        assertThat(result).hasSize(2);
        verify(taskRepository, times(1))
                .findByStudentIdAndStatus(1L, TaskStatus.PENDING);
    }

    @Test
    @DisplayName("getAllTasks: no filters -> returns all tasks")
    void getAllTasks_noFilters_returnsAll() {
        Task t1 = buildTask(1L, "T1", "D1", LocalDate.now(), TaskStatus.PENDING, 1L);

        when(taskRepository.findAll()).thenReturn(List.of(t1));
        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(buildStudent(1L, "Alice", "alice@example.com")));

        List<TaskResponseDTO> result = taskService.getAllTasks(null, null);

        assertThat(result).hasSize(1);
        verify(taskRepository, times(1)).findAll();
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private Student buildStudent(Long id, String name, String email) {
        Student s = new Student();
        s.setStudentId(id);
        s.setStudentName(name);
        s.setStudentEmailId(email);
        s.setCreatedOn(LocalDate.now());
        s.setUpdatedOn(LocalDate.now());
        return s;
    }

    private Task buildTask(Long id,
                           String title,
                           String description,
                           LocalDate dueDate,
                           TaskStatus status,
                           Long studentId) {
        Task t = new Task();
        t.setTaskId(id);
        t.setTitle(title);
        t.setDescription(description);
        t.setDueDate(dueDate);
        t.setStatus(status);
        t.setStudentId(studentId);
        t.setCreatedOn(LocalDate.now());
        t.setUpdatedOn(LocalDate.now());
        return t;
    }
}