package com.example.agentops.service;

import com.example.agentops.dto.CreateTaskRequest;
import com.example.agentops.dto.TaskDetailResponse;
import com.example.agentops.dto.TaskLogResponse;
import com.example.agentops.entity.OpsTask;
import com.example.agentops.entity.OpsTaskLog;
import com.example.agentops.enums.TaskStatus;
import com.example.agentops.repository.OpsTaskLogRepository;
import com.example.agentops.repository.OpsTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OpsTaskService {
    private final OpsTaskRepository taskRepository;
    private final OpsTaskLogRepository logRepository;
    private final SupervisorAgentService supervisorAgentService;

    @Transactional
    public Long createTask(CreateTaskRequest request) {
        OpsTask task = new OpsTask();
        task.setTaskType(request.getTaskType());
        task.setTitle(request.getTitle());
        task.setRequirement(request.getRequirement());
        task.setStatus(TaskStatus.CREATED);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
        supervisorAgentService.runTask(task.getId());
        return task.getId();
    }

    public TaskDetailResponse getTaskDetail(Long taskId) {
        OpsTask task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("任务不存在: " + taskId));
        List<OpsTaskLog> logs = logRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
        List<TaskLogResponse> logResponses = logs.stream().map(log -> TaskLogResponse.builder()
                .agentType(log.getAgentType()).stepName(log.getStepName()).input(log.getInput()).output(log.getOutput())
                .success(log.getSuccess()).createdAt(log.getCreatedAt()).build()).toList();
        return TaskDetailResponse.builder().id(task.getId()).taskType(task.getTaskType()).title(task.getTitle())
                .requirement(task.getRequirement()).status(task.getStatus()).finalResult(task.getFinalResult())
                .createdAt(task.getCreatedAt()).updatedAt(task.getUpdatedAt()).logs(logResponses).build();
    }

    public List<TaskDetailResponse> listTasks() {
        return taskRepository.findAll().stream().map(task -> TaskDetailResponse.builder()
                .id(task.getId()).taskType(task.getTaskType()).title(task.getTitle()).requirement(task.getRequirement())
                .status(task.getStatus()).finalResult(task.getFinalResult()).createdAt(task.getCreatedAt()).updatedAt(task.getUpdatedAt())
                .logs(List.of()).build()).toList();
    }
}
