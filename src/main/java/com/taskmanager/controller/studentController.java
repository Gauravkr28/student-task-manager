package com.taskmanager.controller;

import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class studentController {
    @Autowired
    private StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponseDTO> createStudent( @Valid @RequestBody StudentRequestDTO dto){
        return new ResponseEntity<>(studentService.createStudent(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public List<StudentResponseDTO> getStudents(@RequestParam(required = false) Long studentId){
            return studentService.getAllStudents(studentId);
    }
}
