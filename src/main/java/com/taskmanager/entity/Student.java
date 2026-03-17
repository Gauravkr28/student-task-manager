package com.taskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Data
public class Student {
    @Id
   //    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;  // TODO : UUID

    @Column(nullable = false)
    private String studentName;


    @Column(nullable = false, unique = true)
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email cannot be empty")
    private String studentEmailId;

    private LocalDate createdOn;
    private LocalDate updatedOn;

    @PrePersist
    protected  void onCreate(){
        createdOn=LocalDate.now();
        updatedOn=LocalDate.now();
    }


    // I have to also create onUpdate() method
}
