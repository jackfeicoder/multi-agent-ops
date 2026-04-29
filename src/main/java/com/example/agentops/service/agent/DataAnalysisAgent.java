package com.example.agentops.service.agent;

import com.example.agentops.enums.AgentType;
import com.example.agentops.service.Agent;
import com.example.agentops.service.AgentContext;
import com.example.agentops.service.AgentResult;
import org.springframework.stereotype.Component;

@Component
public class DataAnalysisAgent implements Agent {
    @Override public AgentType type() { return AgentType.DATA_ANALYSIS; }
    @Override public AgentResult execute(AgentContext context) {
        String output = """
                【数据分析 Agent 输出】
                核心痛点：传统运营依赖人工拆需求、查数据、写文案、做审核和发布，流程割裂、耗时长、结果不可追踪。
                用户画像：潜在用户、活跃用户、沉默用户。
                关键指标：曝光量、点击率、转化率、留存率、ROI。
                运营机会：通过内容种草、分层触达、A/B 测试和数据回收形成自动化运营闭环。
                """;
        context.putMemory("dataAnalysis", output);
        return AgentResult.success("运营数据与用户洞察分析", output);
    }
}
