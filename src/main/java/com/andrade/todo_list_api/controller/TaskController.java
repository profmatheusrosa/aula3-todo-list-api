// This class is responsible for handling tasks related to the Todo List API.
// It includes methods for creating, updating, deleting, and retrieving tasks.
// Each method is designed to interact with the service layer to perform business logic.

package com.andrade.todo_list_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.andrade.todo_list_api.service.TaskService;
import com.andrade.todo_list_api.domain.Task;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // This method retrieves all tasks from the database.
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        // Call the service to get all tasks
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    // This method creates a new task in the database.
    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        // Call the service to save the new task
        Task createdTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    // Additional methods for updating and deleting tasks can be added here.
    // ...existing code...
}
