package uk.gov.hmcts.reform.dev.services;

import org.springframework.stereotype.Service;
import uk.gov.hmcts.reform.dev.models.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final Map<Long, Task> taskStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Task createTask(Task task) {
        Long id = idGenerator.getAndIncrement();
        task.setId(id);
        taskStore.put(id, task);
        return task;
    }

    public Optional<Task> getTaskById(Long id) {
        return Optional.ofNullable(taskStore.get(id));
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(taskStore.values());
    }

    public Optional<Task> updateTaskStatus(Long id, String status) {
        Task task = taskStore.get(id);
        if (task != null) {
            task.setStatus(status);
            return Optional.of(task);
        }
        return Optional.empty();
    }

    public boolean deleteTask(Long id) {
        return taskStore.remove(id) != null;
    }
}
