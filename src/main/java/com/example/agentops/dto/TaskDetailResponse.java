package com.example.agentops.dto;

import com.example.agentops.enums.TaskStatus;
import com.example.agentops.enums.TaskType;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Builder
public class TaskDetailResponse {
    private Long id;
    private TaskType taskType;
    private String title;
    private String requirement;
    private TaskStatus status;
    private String finalResult;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TaskLogResponse> logs;
}
