package com.taskmanager.mapper;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.entity.Task;

public class TaskMapper {

    public TaskResponseDTO toDTO(Task task, Student student) {
        if (task == null) {
            return null;
        }

        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setTaskId(task.getTaskId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setDueDate(task.getDueDate());
        dto.setStudentId(task.getStudentId());
        dto.setStatus(task.getStatus());
        if (student != null) {
            dto.setStudentName(student.getStudentName());
            dto.setStudentEmailId(student.getStudentEmailId());
        }
        return dto;
    }

    public Task toEntity(TaskRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setStudentId(dto.getStudentId());

        return task;
    }
}