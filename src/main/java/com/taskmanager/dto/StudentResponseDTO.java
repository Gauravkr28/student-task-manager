package com.taskmanager.dto;


import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class StudentResponseDTO {
    private Long studentId;
    private String studentName;
    private String studentEmailId;

}
