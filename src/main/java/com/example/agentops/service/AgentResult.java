package com.example.agentops.service;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class AgentResult {
    private boolean success;
    private String stepName;
    private String output;
    public static AgentResult success(String stepName, String output) {
        return AgentResult.builder().success(true).stepName(stepName).output(output).build();
    }
    public static AgentResult failed(String stepName, String output) {
        return AgentResult.builder().success(false).stepName(stepName).output(output).build();
    }
}
