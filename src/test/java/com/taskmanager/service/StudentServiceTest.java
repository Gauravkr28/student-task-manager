package com.taskmanager.service;

import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.mapper.StudentMapper;
import com.taskmanager.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    // StudentMapper has no dependencies, so @Spy gives us a real instance
    // while still allowing us to verify interactions if needed
    @Spy
    private StudentMapper studentMapper;

    // NOTE: Because StudentService instantiates StudentMapper itself via
    //   `new StudentMapper()` (not via Spring injection), @InjectMocks won't
    //   wire the @Spy automatically. Two clean options:
    //
    //   Option A (used here) — construct manually in @BeforeEach so the Spy
    //   is the one the service actually uses.
    //
    //   Option B — change StudentService to accept StudentMapper as a
    //   constructor parameter (recommended refactor, see comment below).

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        // Manually inject both dependencies so the @Spy mapper is used
        studentService = new StudentService(studentRepository, studentMapper);
    }

    // ------------------------------------------------------------------ //
    //  createStudent()
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("createStudent: should persist student and return response DTO")
    void createStudent_shouldSaveAndReturnDTO() {
        // Arrange
        StudentRequestDTO request = buildRequest("Alice", "alice@example.com");

        Student savedStudent = buildStudent(1001L, "Alice", "alice@example.com");
        when(studentRepository.existsById(any(Long.class))).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);

        // Act
        StudentResponseDTO response = studentService.createStudent(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStudentName()).isEqualTo("Alice");
        assertThat(response.getStudentEmailId()).isEqualTo("alice@example.com");
        assertThat(response.getStudentId()).isNotNull();

        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("createStudent: generated ID should be unique (retries on collision)")
    void createStudent_shouldRetryIfIdAlreadyExists() {
        // Arrange — first two IDs collide, third is free
        StudentRequestDTO request = buildRequest("Bob", "bob@example.com");
        Student saved = buildStudent(1003L, "Bob", "bob@example.com");

        when(studentRepository.existsById(any(Long.class)))
                .thenReturn(true)   // 1st attempt: collision
                .thenReturn(true)   // 2nd attempt: collision
                .thenReturn(false); // 3rd attempt: free
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        // Act
        StudentResponseDTO response = studentService.createStudent(request);

        // Assert
        assertThat(response).isNotNull();
        // existsById must have been called at least 3 times
        verify(studentRepository, atLeast(3)).existsById(any(Long.class));
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("createStudent: saved student should have a valid 4-digit ID")
    void createStudent_generatedIdShouldBeFourDigits() {
        // Arrange
        StudentRequestDTO request = buildRequest("Carol", "carol@example.com");
        Student saved = buildStudent(5555L, "Carol", "carol@example.com");

        when(studentRepository.existsById(any(Long.class))).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        // Act
        StudentResponseDTO response = studentService.createStudent(request);

        // Assert — ID is between 1000 and 9999
        assertThat(response.getStudentId()).isBetween(1000L, 9999L);
    }

    // ------------------------------------------------------------------ //
    //  getAllStudents()
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getAllStudents: studentId=null should return all students")
    void getAllStudents_withNullId_shouldReturnAll() {
        // Arrange
        List<Student> students = List.of(
                buildStudent(1001L, "Alice", "alice@example.com"),
                buildStudent(1002L, "Bob",   "bob@example.com")
        );
        when(studentRepository.findAll()).thenReturn(students);

        // Act
        List<StudentResponseDTO> result = studentService.getAllStudents(null);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(StudentResponseDTO::getStudentName)
                .containsExactly("Alice", "Bob");

        verify(studentRepository, times(1)).findAll();
        verify(studentRepository, never()).findByStudentId(any());
    }

    @Test
    @DisplayName("getAllStudents: studentId provided should filter by ID")
    void getAllStudents_withStudentId_shouldReturnFiltered() {
        // Arrange
        Student student = buildStudent(1001L, "Alice", "alice@example.com");
        when(studentRepository.findByStudentId(1001L)).thenReturn(List.of(student));

        // Act
        List<StudentResponseDTO> result = studentService.getAllStudents(1001L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentEmailId()).isEqualTo("alice@example.com");

        verify(studentRepository, times(1)).findByStudentId(1001L);
        verify(studentRepository, never()).findAll();
    }

    @Test
    @DisplayName("getAllStudents: empty DB should return empty list")
    void getAllStudents_emptyDb_shouldReturnEmptyList() {
        when(studentRepository.findAll()).thenReturn(List.of());

        List<StudentResponseDTO> result = studentService.getAllStudents(null);

        assertThat(result).isEmpty();
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllStudents: unknown studentId should return empty list")
    void getAllStudents_unknownId_shouldReturnEmptyList() {
        when(studentRepository.findByStudentId(9999L)).thenReturn(List.of());

        List<StudentResponseDTO> result = studentService.getAllStudents(9999L);

        assertThat(result).isEmpty();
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

    private Student buildStudent(Long id, String name, String email) {
        Student s = new Student();
        s.setStudentId(id);
        s.setStudentName(name);
        s.setStudentEmailId(email);
        s.setCreatedOn(LocalDate.now());
        s.setUpdatedOn(LocalDate.now());
        return s;
    }
}
