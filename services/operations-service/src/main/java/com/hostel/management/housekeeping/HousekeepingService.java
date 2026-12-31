package com.hostel.management.housekeeping;

import com.hostel.management.common.ApiException;
import com.hostel.management.housekeeping.dto.HousekeepingTaskRequest;
import com.hostel.management.housekeeping.dto.HousekeepingTaskResponse;
import com.hostel.management.housekeeping.dto.UpdateHousekeepingTaskRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HousekeepingService {
    private final HousekeepingTaskRepository tasks;

    public HousekeepingService(HousekeepingTaskRepository tasks) {
        this.tasks = tasks;
    }

    @Transactional(readOnly = true)
    public List<HousekeepingTaskResponse> getTasks() {
        return tasks.findAll().stream().map(HousekeepingTaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public HousekeepingTaskResponse getTask(String taskId) {
        return HousekeepingTaskResponse.from(findTask(taskId));
    }

    @Transactional
    public HousekeepingTaskResponse createTask(HousekeepingTaskRequest request) {
        return HousekeepingTaskResponse.from(tasks.save(new HousekeepingTask(
                request.roomNumber().trim(),
                request.taskType().trim(),
                request.description().trim(),
                request.priority().trim().toUpperCase())));
    }

    @Transactional
    public HousekeepingTaskResponse updateTask(String taskId, UpdateHousekeepingTaskRequest request) {
        HousekeepingTask task = findTask(taskId);
        task.update(
                trim(request.roomNumber()),
                trim(request.taskType()),
                trim(request.description()),
                request.priority() == null ? null : request.priority().trim().toUpperCase(),
                request.status());
        return HousekeepingTaskResponse.from(task);
    }

    @Transactional
    public void deleteTask(String taskId) {
        tasks.delete(findTask(taskId));
    }

    @Transactional
    public HousekeepingTaskResponse assignTask(String taskId) {
        HousekeepingTask task = findTask(taskId);
        task.assign(null);
        return HousekeepingTaskResponse.from(task);
    }

    @Transactional
    public HousekeepingTaskResponse completeTask(String taskId) {
        HousekeepingTask task = findTask(taskId);
        task.complete();
        return HousekeepingTaskResponse.from(task);
    }

    private HousekeepingTask findTask(String taskId) {
        return tasks.findById(taskId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Housekeeping task not found"));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
