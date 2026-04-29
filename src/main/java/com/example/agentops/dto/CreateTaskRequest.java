package com.example.agentops.dto;

import com.example.agentops.enums.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreateTaskRequest {
    @NotNull(message = "任务类型不能为空")
    private TaskType taskType;
    @NotBlank(message = "任务标题不能为空")
    private String title;
    @NotBlank(message = "任务需求不能为空")
    private String requirement;
}
