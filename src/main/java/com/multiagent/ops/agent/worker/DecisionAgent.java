package com.multiagent.ops.agent.worker;

import com.multiagent.ops.agent.Agent;
import com.multiagent.ops.agent.AgentContext;
import org.springframework.stereotype.Component;

/**
 * DecisionAgent —— 策略决策 Agent。
 * 综合数据分析和合规审核结果，制定最终发布策略，包括渠道、时间和目标人群。
 */
@Component
public class DecisionAgent implements Agent {

    public static final String NAME = "DecisionAgent";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String execute(AgentContext context) throws Exception {
        String analysisResult = context.getResult(DataAnalysisAgent.NAME);
        String reviewResult = context.getResult(ReviewAgent.NAME);

        // 根据审核状态决定策略
        boolean reviewPassed = reviewResult != null && reviewResult.contains("通过 ✅");

        String decision;
        if (reviewPassed) {
            decision = "[策略决策报告]\n" +
                    "决策状态：已批准发布 ✅\n\n" +
                    "发布策略：\n" +
                    "  - 发布渠道：App 推送通知（优先级最高）、首页 Banner、消息中心\n" +
                    "  - 目标人群：近30日活跃用户 + 近90日有购买记录用户\n" +
                    "  - 预计触达人数：约 85,000 人\n" +
                    "  - 推荐发布时间：工作日 19:30（用户活跃高峰）\n" +
                    "  - A/B 测试方案：标题文案 A/B 测试，各占 50% 流量\n" +
                    "  - 预期转化率目标：≥ 5%\n\n" +
                    "数据支撑摘要：" + (analysisResult != null
                        ? analysisResult.substring(0, Math.min(80, analysisResult.length())) + "..."
                        : "N/A");
        } else {
            decision = "[策略决策报告]\n" +
                    "决策状态：暂缓发布 ⚠️\n\n" +
                    "暂缓原因：内容审核未通过，需修改后重新进入流程。\n" +
                    "审核详情：" + (reviewResult != null ? reviewResult : "N/A");
        }

        context.putResult(NAME, decision);
        return decision;
    }
}
