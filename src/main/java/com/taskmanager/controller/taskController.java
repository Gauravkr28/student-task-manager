package com.taskmanager.controller;


import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController

@RequestMapping("/api/task")
public class taskController {
    @Autowired
    private TaskService taskService;
//
//    private final TaskService taskService;
//    public taskController(TaskService taskService) {
//        this.taskService = taskService;
//    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO dto){
        return new ResponseEntity<>(taskService.createTask(dto), HttpStatus.CREATED);
    }

    @GetMapping   //TODO : Understand this one
    public List<TaskResponseDTO> getTasks(@RequestParam(required = false) Long studentId,
                                          @RequestParam(required = false)TaskStatus status){
        return taskService.getAllTasks(studentId,status);
    }

    @GetMapping("/{id}")
    public TaskResponseDTO getTask(@PathVariable Long id){
        return taskService.getTaskByTaskId(id);
    }

    @PutMapping("/{id}")   // TODO : How to do this with PATCH Method
    public TaskResponseDTO updateTask(@PathVariable Long id,@RequestBody TaskRequestDTO dto){
        return taskService.updateTask(id,dto);
    }

    @DeleteMapping("/{id}")
    public String deleteTask(@PathVariable Long id){
        return taskService.deleteTask(id);
    }

    @PatchMapping("/{id}")
    public TaskResponseDTO patchTask(
            @PathVariable Long id,
            @RequestBody TaskRequestDTO dto
    ) {
        return taskService.updateTaskPatch(id, dto);
    }

}
