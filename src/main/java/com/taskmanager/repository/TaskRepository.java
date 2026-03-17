package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface TaskRepository extends JpaRepository<Task,Long> {  //??why Task and Long here
    Optional<Task> findByTaskId(Long taskId);    //   ??? WHY Optional ???
    List<Task> findByStudentId(Long studentId);
    List<Task> findByStatus(TaskStatus status);
    List<Task>  findByStudentIdAndStatus(Long studentId, TaskStatus status);

}
