package com.example.agentops.controller;

import com.example.agentops.dto.CreateTaskRequest;
import com.example.agentops.dto.CreateTaskResponse;
import com.example.agentops.dto.TaskDetailResponse;
import com.example.agentops.service.OpsTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class OpsTaskController {
    private final OpsTaskService taskService;
    @PostMapping
    public CreateTaskResponse createTask(@Valid @RequestBody CreateTaskRequest request) {
        Long taskId = taskService.createTask(request);
        return new CreateTaskResponse(taskId, "任务已创建，多 Agent 正在异步执行");
    }
    @GetMapping("/{taskId}")
    public TaskDetailResponse getTask(@PathVariable Long taskId) { return taskService.getTaskDetail(taskId); }
    @GetMapping
    public List<TaskDetailResponse> listTasks() { return taskService.listTasks(); }
}
