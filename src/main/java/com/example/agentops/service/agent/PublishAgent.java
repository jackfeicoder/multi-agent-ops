package com.example.agentops.service.agent;

import com.example.agentops.enums.AgentType;
import com.example.agentops.service.Agent;
import com.example.agentops.service.AgentContext;
import com.example.agentops.service.AgentResult;
import org.springframework.stereotype.Component;

@Component
public class PublishAgent implements Agent {
    @Override public AgentType type() { return AgentType.PUBLISH; }
    @Override public AgentResult execute(AgentContext context) {
        String output = """
                【发布 Agent 输出】
                当前为模拟发布模式。
                发布计划：内容进入待发布队列；首批渠道为站内消息和社群；预计发布时间为今天 20:00；发布后 24 小时回收数据并进入下一轮优化。
                """;
        context.putMemory("publish", output);
        return AgentResult.success("模拟发布与触达", output);
    }
}
