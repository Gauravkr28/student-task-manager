package com.taskmanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

//@Builder  //TODO : noargs constructor all args constructor
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;

    @Column(nullable = false)
    private String title;       // title should not be NULL

    @Column(nullable = false , length=100)
    @Size(max = 100)
    private String description;  // what if description length is too long

    @Column(nullable = false)
    private  LocalDate dueDate;

    private LocalDate createdOn;
    private  LocalDate updatedOn;

    @PrePersist
    protected  void onCreate(){
        createdOn = LocalDate.now();
        updatedOn = LocalDate.now();
    }

    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    private Long studentId;
}
