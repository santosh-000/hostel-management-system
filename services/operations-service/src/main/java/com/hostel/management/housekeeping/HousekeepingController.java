package com.hostel.management.housekeeping;

import com.hostel.management.common.ApiResponse;
import com.hostel.management.housekeeping.dto.HousekeepingTaskRequest;
import com.hostel.management.housekeeping.dto.HousekeepingTaskResponse;
import com.hostel.management.housekeeping.dto.UpdateHousekeepingTaskRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/housekeeping")
@PreAuthorize("hasRole('ADMIN')")
public class HousekeepingController {
    private final HousekeepingService housekeepingService;

    public HousekeepingController(HousekeepingService housekeepingService) {
        this.housekeepingService = housekeepingService;
    }

    @GetMapping
    public List<HousekeepingTaskResponse> getTasks() {
        return housekeepingService.getTasks();
    }

    @GetMapping("/{taskId}")
    public HousekeepingTaskResponse getTask(@PathVariable String taskId) {
        return housekeepingService.getTask(taskId);
    }

    @PostMapping
    public ApiResponse<HousekeepingTaskResponse> createTask(
            @Valid @RequestBody HousekeepingTaskRequest request) {
        return ApiResponse.success("Housekeeping task created", housekeepingService.createTask(request));
    }

    @PutMapping("/{taskId}")
    public ApiResponse<HousekeepingTaskResponse> updateTask(
            @PathVariable String taskId, @Valid @RequestBody UpdateHousekeepingTaskRequest request) {
        return ApiResponse.success("Housekeeping task updated", housekeepingService.updateTask(taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ApiResponse<Void> deleteTask(@PathVariable String taskId) {
        housekeepingService.deleteTask(taskId);
        return ApiResponse.success("Housekeeping task deleted", null);
    }

    @PostMapping("/{taskId}/assign")
    public ApiResponse<HousekeepingTaskResponse> assignTask(@PathVariable String taskId) {
        return ApiResponse.success("Housekeeping task assigned", housekeepingService.assignTask(taskId));
    }

    @PostMapping("/{taskId}/complete")
    public ApiResponse<HousekeepingTaskResponse> completeTask(@PathVariable String taskId) {
        return ApiResponse.success("Housekeeping task completed", housekeepingService.completeTask(taskId));
    }
}
