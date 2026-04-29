package com.example.agentops.dto;

import com.example.agentops.enums.AgentType;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter @Builder
public class TaskLogResponse {
    private AgentType agentType;
    private String stepName;
    private String input;
    private String output;
    private Boolean success;
    private LocalDateTime createdAt;
}
