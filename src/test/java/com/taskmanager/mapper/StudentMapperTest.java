package com.taskmanager.mapper;

import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class StudentMapperTest {

    private StudentMapper studentMapper;

    @BeforeEach
    void setUp() {
        studentMapper = new StudentMapper();
    }

    // toDTO

    @Test
    @DisplayName("toDTO: should map all fields correctly")
    void toDTO_shouldMapAllFields() {
        Student student = new Student();
        student.setStudentId(1001L);
        student.setStudentName("Alice");
        student.setStudentEmailId("alice@example.com");
        student.setCreatedOn(LocalDate.now());
        student.setUpdatedOn(LocalDate.now());

        StudentResponseDTO dto = studentMapper.toDTO(student);

        assertThat(dto).isNotNull();
        assertThat(dto.getStudentId()).isEqualTo(1001L);
        assertThat(dto.getStudentName()).isEqualTo("Alice");
        assertThat(dto.getStudentEmailId()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("toDTO: null input should return null")
    void toDTO_nullInput_shouldReturnNull() {
        assertThat(studentMapper.toDTO(null)).isNull();
    }

    // toEntity

    @Test
    @DisplayName("toEntity: should map request fields to Student entity")
    void toEntity_shouldMapRequestFields() {
        StudentRequestDTO dto = new StudentRequestDTO();
        dto.setStudentName("Bob");
        dto.setStudentEmailId("bob@example.com");

        Student student = studentMapper.toEntity(dto);

        assertThat(student).isNotNull();
        assertThat(student.getStudentName()).isEqualTo("Bob");
        assertThat(student.getStudentEmailId()).isEqualTo("bob@example.com");
    }

    @Test
    @DisplayName("toEntity: null input should return null")
    void toEntity_nullInput_shouldReturnNull() {
        assertThat(studentMapper.toEntity(null)).isNull();
    }

    @Test
    @DisplayName("toEntity: studentId should not be set by mapper")
    void toEntity_studentIdShouldBeNull() {
        StudentRequestDTO dto = new StudentRequestDTO();
        dto.setStudentName("Carol");
        dto.setStudentEmailId("carol@example.com");

        Student student = studentMapper.toEntity(dto);

        assertThat(student.getStudentId()).isNull();
    }

    @Test
    @DisplayName("toEntity: created/updated dates should not be set by mapper")
    void toEntity_dateFieldsShouldBeNull() {
        StudentRequestDTO dto = new StudentRequestDTO();
        dto.setStudentName("Dave");
        dto.setStudentEmailId("dave@example.com");

        Student student = studentMapper.toEntity(dto);

        assertThat(student.getCreatedOn()).isNull();
        assertThat(student.getUpdatedOn()).isNull();
    }

    // Round-trip

    @Test
    @DisplayName("round-trip: toEntity then toDTO should preserve name and email")
    void roundTrip_toEntityThenToDTO_shouldPreserveData() {
        StudentRequestDTO request = new StudentRequestDTO();
        request.setStudentName("Eve");
        request.setStudentEmailId("eve@example.com");

        Student entity = studentMapper.toEntity(request);
        entity.setStudentId(2001L); // simulate ID assigned by service

        StudentResponseDTO response = studentMapper.toDTO(entity);

        assertThat(response.getStudentName()).isEqualTo(request.getStudentName());
        assertThat(response.getStudentEmailId()).isEqualTo(request.getStudentEmailId());
        assertThat(response.getStudentId()).isEqualTo(2001L);
    }
}