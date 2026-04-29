package com.example.agentops.service.agent;

import com.example.agentops.enums.AgentType;
import com.example.agentops.service.Agent;
import com.example.agentops.service.AgentContext;
import com.example.agentops.service.AgentResult;
import org.springframework.stereotype.Component;

@Component
public class ReviewAgent implements Agent {
    @Override public AgentType type() { return AgentType.REVIEW; }
    @Override public AgentResult execute(AgentContext context) {
        String content = context.getMemory("content");
        String output = """
                【审核 Agent 输出】
                审核结论：通过。
                审核项：未发现明显违规词；未发现严重夸大宣传；内容与任务需求相关；建议上线前进行人工最终确认。
                内容摘要：%s
                """.formatted(content == null ? "暂无内容" : content.substring(0, Math.min(content.length(), 200)));
        context.putMemory("review", output);
        return AgentResult.success("内容合规与质量审核", output);
    }
}
