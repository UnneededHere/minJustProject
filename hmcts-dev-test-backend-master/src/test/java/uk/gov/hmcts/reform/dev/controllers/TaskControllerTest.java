package uk.gov.hmcts.reform.dev.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.gov.hmcts.reform.dev.dto.CreateTaskRequest;
import uk.gov.hmcts.reform.dev.dto.UpdateStatusRequest;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.services.TaskService;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TaskControllerTest {

    private TaskController taskController;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
        taskController = new TaskController(taskService);
    }

    @Test
    void createTask_shouldReturnCreatedTask() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        request.setDescription("Test Description");
        request.setStatus("TODO");
        request.setDueDateTime(LocalDateTime.now().plusDays(1));

        ResponseEntity<Task> response = taskController.createTask(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test Task", response.getBody().getTitle());
        assertEquals("Test Description", response.getBody().getDescription());
        assertEquals("TODO", response.getBody().getStatus());
    }

    @Test
    void createTask_withBlankTitle_shouldReturnBadRequest() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("");

        ResponseEntity<Task> response = taskController.createTask(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void createTask_withNullTitle_shouldReturnBadRequest() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setDescription("Description without title");

        ResponseEntity<Task> response = taskController.createTask(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void createTask_withDefaultStatus_shouldSetTodo() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");

        ResponseEntity<Task> response = taskController.createTask(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("TODO", response.getBody().getStatus());
    }

    @Test
    void getTaskById_existingTask_shouldReturnTask() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        ResponseEntity<Task> createResponse = taskController.createTask(request);
        Long taskId = createResponse.getBody().getId();

        ResponseEntity<Task> response = taskController.getTaskById(taskId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(taskId, response.getBody().getId());
    }

    @Test
    void getTaskById_nonExistingTask_shouldReturnNotFound() {
        ResponseEntity<Task> response = taskController.getTaskById(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getAllTasks_shouldReturnAllTasks() {
        CreateTaskRequest request1 = new CreateTaskRequest();
        request1.setTitle("Task 1");
        taskController.createTask(request1);

        CreateTaskRequest request2 = new CreateTaskRequest();
        request2.setTitle("Task 2");
        taskController.createTask(request2);

        ResponseEntity<List<Task>> response = taskController.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void updateTaskStatus_existingTask_shouldUpdateStatus() {
        CreateTaskRequest createRequest = new CreateTaskRequest();
        createRequest.setTitle("Test Task");
        createRequest.setStatus("TODO");
        ResponseEntity<Task> createResponse = taskController.createTask(createRequest);
        Long taskId = createResponse.getBody().getId();

        UpdateStatusRequest updateRequest = new UpdateStatusRequest();
        updateRequest.setStatus("IN_PROGRESS");

        ResponseEntity<Task> response = taskController.updateTaskStatus(taskId, updateRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("IN_PROGRESS", response.getBody().getStatus());
    }

    @Test
    void updateTaskStatus_nonExistingTask_shouldReturnNotFound() {
        UpdateStatusRequest updateRequest = new UpdateStatusRequest();
        updateRequest.setStatus("COMPLETED");

        ResponseEntity<Task> response = taskController.updateTaskStatus(999L, updateRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateTaskStatus_withBlankStatus_shouldReturnBadRequest() {
        CreateTaskRequest createRequest = new CreateTaskRequest();
        createRequest.setTitle("Test Task");
        ResponseEntity<Task> createResponse = taskController.createTask(createRequest);
        Long taskId = createResponse.getBody().getId();

        UpdateStatusRequest updateRequest = new UpdateStatusRequest();
        updateRequest.setStatus("");

        ResponseEntity<Task> response = taskController.updateTaskStatus(taskId, updateRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void deleteTask_existingTask_shouldReturnNoContent() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        ResponseEntity<Task> createResponse = taskController.createTask(request);
        Long taskId = createResponse.getBody().getId();

        ResponseEntity<Void> response = taskController.deleteTask(taskId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void deleteTask_nonExistingTask_shouldReturnNotFound() {
        ResponseEntity<Void> response = taskController.deleteTask(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteTask_shouldRemoveFromList() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Test Task");
        ResponseEntity<Task> createResponse = taskController.createTask(request);
        Long taskId = createResponse.getBody().getId();

        taskController.deleteTask(taskId);

        ResponseEntity<Task> getResponse = taskController.getTaskById(taskId);
        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }
}
