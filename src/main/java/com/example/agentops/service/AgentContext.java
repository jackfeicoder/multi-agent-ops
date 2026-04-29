package com.example.agentops.service;

import com.example.agentops.enums.TaskType;
import lombok.Builder;
import lombok.Getter;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter @Builder
public class AgentContext {
    private Long taskId;
    private TaskType taskType;
    private String title;
    private String requirement;
    @Builder.Default
    private Map<String, String> memory = new LinkedHashMap<>();
    public void putMemory(String key, String value) { memory.put(key, value); }
    public String getMemory(String key) { return memory.get(key); }
}
