package com.taskmanager.repository;

import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface StudentRepository extends JpaRepository<Student,Long> {
    List<Student> findByStudentId(Long studentId);
}
