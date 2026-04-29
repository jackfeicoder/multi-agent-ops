package com.example.agentops.service.agent;

import com.example.agentops.enums.AgentType;
import com.example.agentops.service.Agent;
import com.example.agentops.service.AgentContext;
import com.example.agentops.service.AgentResult;
import org.springframework.stereotype.Component;

@Component
public class ContentAgent implements Agent {
    @Override public AgentType type() { return AgentType.CONTENT; }
    @Override public AgentResult execute(AgentContext context) {
        String analysis = context.getMemory("dataAnalysis");
        String output = """
                【内容生成 Agent 输出】
                内容主题：用多 Agent 把运营流程从人工串联变成自动闭环。
                标题方案：
                1. 运营团队为什么需要一个自动化 Agent？
                2. 从数据分析到发布执行，多 Agent 如何提升运营效率？
                3. 让运营任务自动流转：多 Agent 协同实践。

                正文示例：
                传统运营中，数据分析、内容生产、审核决策和发布复盘往往分散在不同人员和工具中，沟通成本高、响应速度慢。
                本系统通过 Supervisor Agent 统一编排多个业务 Agent，让复杂运营任务自动拆解并按链路执行，从而提升效率和可追踪性。

                前置分析：
                %s
                """.formatted(analysis == null ? "暂无" : analysis);
        context.putMemory("content", output);
        return AgentResult.success("运营内容生成", output);
    }
}
