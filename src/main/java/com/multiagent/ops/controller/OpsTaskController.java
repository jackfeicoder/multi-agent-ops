package com.multiagent.ops.controller;

import com.multiagent.ops.model.OpsTask;
import com.multiagent.ops.model.TaskLog;
import com.multiagent.ops.service.OpsTaskService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * OpsTaskController —— 运营任务 REST API。
 *
 * POST  /api/tasks          创建并异步执行运营任务
 * GET   /api/tasks          查询所有任务列表
 * GET   /api/tasks/{id}     查询任务详情
 * GET   /api/tasks/{id}/logs 查询任务执行日志
 */
@RestController
@RequestMapping("/api/tasks")
@Validated
public class OpsTaskController {

    private final OpsTaskService opsTaskService;

    public OpsTaskController(OpsTaskService opsTaskService) {
        this.opsTaskService = opsTaskService;
    }

    /**
     * 提交运营任务，异步触发多 Agent 协同执行。
     *
     * @param request 包含 title 和 description 的请求体
     * @return 已创建的任务对象
     */
    @PostMapping
    public ResponseEntity<OpsTask> submitTask(@RequestBody @Validated TaskRequest request) {
        OpsTask task = opsTaskService.createTask(request.title(), request.description());
        opsTaskService.executeTaskAsync(task.getId());
        return ResponseEntity.accepted().body(task);
    }

    /**
     * 查询所有运营任务。
     */
    @GetMapping
    public ResponseEntity<List<OpsTask>> listTasks() {
        return ResponseEntity.ok(opsTaskService.listAllTasks());
    }

    /**
     * 查询指定任务的详情（包含汇总结果）。
     */
    @GetMapping("/{id}")
    public ResponseEntity<OpsTask> getTask(@PathVariable Long id) {
        return opsTaskService.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 查询指定任务的每个 Agent 执行日志。
     */
    @GetMapping("/{id}/logs")
    public ResponseEntity<List<TaskLog>> getTaskLogs(@PathVariable Long id) {
        return ResponseEntity.ok(opsTaskService.getTaskLogs(id));
    }

    /**
     * 健康检查接口。
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "multi-agent-ops"));
    }

    /**
     * 任务请求 DTO。
     */
    public record TaskRequest(
            @NotBlank(message = "任务标题不能为空") String title,
            @NotBlank(message = "任务描述不能为空") String description
    ) {}
}
