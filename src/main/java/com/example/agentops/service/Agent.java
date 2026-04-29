package com.example.agentops.service;
import com.example.agentops.enums.AgentType;
public interface Agent {
    AgentType type();
    AgentResult execute(AgentContext context);
}
