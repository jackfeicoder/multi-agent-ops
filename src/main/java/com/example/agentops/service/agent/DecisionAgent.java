package com.example.agentops.service.agent;

import com.example.agentops.enums.AgentType;
import com.example.agentops.service.Agent;
import com.example.agentops.service.AgentContext;
import com.example.agentops.service.AgentResult;
import org.springframework.stereotype.Component;

@Component
public class DecisionAgent implements Agent {
    @Override public AgentType type() { return AgentType.DECISION; }
    @Override public AgentResult execute(AgentContext context) {
        String output = """
                【决策 Agent 输出】
                推荐执行策略：
                1. 发布渠道：公众号、社群、站内消息、知乎/小红书等内容平台。
                2. 发布时间：工作日 12:00 或 20:00。
                3. 用户分层：新用户强调产品价值，活跃用户强调效率提升，沉默用户强调召回权益。
                4. A/B 测试：准备两个标题版本，观察点击率和转化率。
                5. 风险控制：先小流量发布，数据达标后扩大投放。
                """;
        context.putMemory("decision", output);
        return AgentResult.success("运营策略决策", output);
    }
}
