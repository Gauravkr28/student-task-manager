package com.taskmanager.service;


import com.taskmanager.dto.StudentRequestDTO;
import com.taskmanager.dto.StudentResponseDTO;
import com.taskmanager.mapper.StudentMapper;
import com.taskmanager.repository.StudentRepository;
import com.taskmanager.entity.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.taskmanager.mapper.StudentMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
public class StudentService  {
      //@Autowired
    private  final StudentRepository studentRepository ;
    private final StudentMapper studentMapper ; //= new StudentMapper();

    public StudentService(StudentRepository studentRepository , StudentMapper studentMapper){
        this.studentRepository = studentRepository;
        //this.studentMapper = studentMapper;
        this.studentMapper = studentMapper;
    }

    public StudentResponseDTO createStudent(StudentRequestDTO dto){

        Student student = studentMapper.toEntity(dto);
        student.setStudentId(generateStudentId());
        //Student student = studentMapper.toEntity(dto); // use mapper
        Student saved = studentRepository.save(student);
        return studentMapper.toDTO(saved);


        //return response;

    }

    public List<StudentResponseDTO> getAllStudents(Long studentId) {
        List<Student> students;
        if(studentId!=null){
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException(
                            "Student not found with id: " + studentId));
            students = studentRepository.findByStudentId(studentId);

        }
        else{
            students = studentRepository.findAll();
        }
        return students.stream().map(studentMapper::toDTO).toList();
    }

    private Long generateStudentId() {
        Long id;
        do {
            id = (long) (1000 + new Random().nextInt(9000)); // generates 1000-9999
        } while (studentRepository.existsById(id));
        return id;
    }





}
