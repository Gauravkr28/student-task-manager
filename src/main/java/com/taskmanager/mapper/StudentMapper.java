package com.taskmanager.mapper;

import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentResponseDTO toDTO(Student student) {
        if (student == null) return null;

        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setStudentId(student.getStudentId());
        dto.setStudentName(student.getStudentName());
        dto.setStudentEmailId(student.getStudentEmailId());

        return dto;
    }

    public Student toEntity(StudentRequestDTO dto) {
        if (dto == null) return null;

        Student student = new Student();
        student.setStudentName(dto.getStudentName());
        student.setStudentEmailId(dto.getStudentEmailId());

        return student;
    }
}