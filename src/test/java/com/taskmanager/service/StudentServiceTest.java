package com.taskmanager.service;

import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.mapper.StudentMapper;
import com.taskmanager.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentService studentService;

    public StudentServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllStudents() {

        Student student = new Student();
        student.setStudentId(1L);
        student.setStudentName("Rahul");
        student.setStudentEmailId("rahul@test.com");

        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setStudentId(1L);
        dto.setStudentName("Rahul");
        dto.setStudentEmailId("rahul@test.com");

        when(studentRepository.findAll()).thenReturn(List.of(student));
        when(studentMapper.toDTO(student)).thenReturn(dto);

        List<StudentResponseDTO> result = studentService.getAllStudents(null);

        assertEquals(1, result.size());
        assertEquals("Rahul", result.get(0).getStudentName());

        verify(studentRepository, times(1)).findAll();
    }
}