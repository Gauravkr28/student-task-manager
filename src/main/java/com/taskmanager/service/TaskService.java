package com.taskmanager.service;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Student;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.exception.StudentNotFoundException;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.mapper.StudentMapper;
import com.taskmanager.mapper.TaskMapper;
import com.taskmanager.repository.StudentRepository;
import com.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import com.taskmanager.entity.Task;

import java.util.*;
import java.time.LocalDate;

@Service
public class TaskService {
    //@Autowired
    private final TaskRepository taskRepository;
    //@Autowired
    private final StudentRepository studentRepository;

    private final StudentMapper studentMapper = new StudentMapper();
    private final TaskMapper taskMapper = new TaskMapper();
    //private final TaskMapper taskMapper;
    public TaskService(TaskRepository taskRepository, StudentRepository studentRepository ) {
        this.taskRepository = taskRepository;
        this.studentRepository = studentRepository;
        //this.taskMapper = taskMapper;

    }
    public TaskResponseDTO createTask(TaskRequestDTO dto){
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + dto.getStudentId()));
        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setStudentId(dto.getStudentId());
//        task.setStatus(TaskStatus.Pending);
        if(dto.getDueDate().isBefore(LocalDate.now())){
            task.setStatus(TaskStatus.EXPIRED);
        }else{
            task.setStatus(TaskStatus.PENDING);
        }
        task.setCreatedOn(LocalDate.now());
        Task saved=taskRepository.save(task);

        return taskMapper.toDTO(saved , student);
    }
    public TaskResponseDTO getTaskByTaskId(Long id){
        Task task = taskRepository.findByTaskId(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
        Student student = studentRepository.findById(task.getStudentId())
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + task.getStudentId()));

        return taskMapper.toDTO(task, student);
    }

    public List<TaskResponseDTO> getAllTasks(Long studentId , TaskStatus status) {
        List<Task> tasks;
        if (studentId != null && status != null)
            tasks = taskRepository.findByStudentIdAndStatus(studentId, status);
        else if (studentId != null)
            tasks = taskRepository.findByStudentId(studentId);
        else if (status != null)
            tasks = taskRepository.findByStatus(status);
        else
            tasks = taskRepository.findAll();
        return tasks.stream().map(task -> {
            Student student = studentRepository.findById(task.getStudentId()).orElse(null);
            return taskMapper.toDTO(task, student);
        }).toList();
    }



//    public TaskService(TaskMapper taskMapper) {
//        this.taskMapper = taskMapper;
//    }
public TaskResponseDTO getTask(Task task) {     // TODO : Why does it even exist
    Student student = studentRepository.findById(task.getStudentId())
            .orElse(null); // or throw exception if you want
    return taskMapper.toDTO(task, student);
}


//    private TaskResponseDTO mapToResponse(Task task){
//        TaskResponseDTO dto = new TaskResponseDTO();
//        dto.setTaskId(task.getTaskId());
//        dto.setTitle(task.getTitle());
//        dto.setDescription(task.getDescription());
//        dto.setStatus(task.getStatus());
//        dto.setDueDate(task.getDueDate());
//        dto.setStudentId(task.getStudentId());
//        return dto;
//    }

    public TaskResponseDTO updateTask(Long id, TaskRequestDTO dto) {
        Task task = taskRepository.findByTaskId(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());           // TODO : How to handle this with PATCH
        task.setUpdatedOn(LocalDate.now());

        Task updated = taskRepository.save(task);
        Student student = studentRepository.findById(updated.getStudentId())
                .orElse(null);

        return taskMapper.toDTO(updated, student);
    }

    public String deleteTask(Long id) {
        Task task = taskRepository.findByTaskId(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
        return "Task " + id + "deleted Successfully";
    }

    public TaskResponseDTO updateTaskPatch(Long id, TaskRequestDTO dto) {
        Task task = taskRepository.findByTaskId(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        // Only update fields if they are provided (non-null)
        if (dto.getTitle() != null) {
            task.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }
        if (dto.getDueDate() != null) {
            task.setDueDate(dto.getDueDate());

            // Update status if dueDate is changed
            if (dto.getDueDate().isBefore(LocalDate.now())) {
                task.setStatus(TaskStatus.EXPIRED);
            } else {
                task.setStatus(TaskStatus.PENDING);
            }
        }

        task.setUpdatedOn(LocalDate.now());

        Task updated = taskRepository.save(task);

        // Fetch student info for response
        Student student = studentRepository.findById(updated.getStudentId())
                .orElse(null);

        return taskMapper.toDTO(updated, student);
    }
}


