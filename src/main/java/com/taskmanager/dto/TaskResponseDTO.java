package com.taskmanager.dto;

import com.taskmanager.entity.TaskStatus;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskResponseDTO {
    private long taskId;
    private  String title;
    private String description;
    private LocalDate dueDate;
    private Long studentId;
    private TaskStatus status;
    private String studentName;     // NEW
    private String studentEmailId;
}
