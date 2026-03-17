import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Task;
import com.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@Test
void testGetTaskById() {

    Task task = new Task();
    task.setTaskId(1L);
    task.setTitle("Task1");

    TaskResponseDTO dto = new TaskResponseDTO();
    dto.setTaskId(1L);
    dto.setTitle("Task1");

    when(taskRepository.findByTaskId(1L)).thenReturn(Optional.of(task));
    when(taskMapper.toDTO(task)).thenReturn(dto);

    TaskService taskService;
    TaskResponseDTO result = taskService.getTaskByTaskId(1L);

    assertEquals("Task1", result.getTitle());
}