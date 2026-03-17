package com.taskmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data // todo : need to add more arguments, read about it
public class StudentRequestDTO {

    @NotBlank(message = "Student name cannot be empty")
    private String studentName;

    @NotBlank(message = "Email cannot be empty")
//    @Email(message = "Invalid email format")
    @Pattern(
            regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Invalid email format"
    )
    private String studentEmailId;
}
