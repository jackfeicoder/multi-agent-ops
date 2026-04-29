package com.multiagent.ops.agent.worker;

import com.multiagent.ops.agent.Agent;
import com.multiagent.ops.agent.AgentContext;
import org.springframework.stereotype.Component;

/**
 * DataAnalysisAgent —— 数据分析 Agent。
 * 负责根据任务描述分析运营数据，输出数据洞察报告，供后续 Agent 参考。
 */
@Component
public class DataAnalysisAgent implements Agent {

    public static final String NAME = "DataAnalysisAgent";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String execute(AgentContext context) throws Exception {
        String taskDescription = context.getTaskDescription();

        // 模拟数据分析：解析任务目标，生成结构化数据洞察
        String analysisReport = String.format(
                "[数据分析报告]\n" +
                "任务目标：%s\n" +
                "关键指标：\n" +
                "  - 目标用户群体：活跃用户 / 新用户 / 流失用户\n" +
                "  - 用户活跃时段：工作日 19:00-22:00，周末 10:00-12:00\n" +
                "  - 近7日页面转化率：3.2%%\n" +
                "  - 近7日内容点击率：8.5%%\n" +
                "数据结论：当前用户对促销类内容响应最强，建议聚焦限时优惠和新品推荐策略。",
                taskDescription
        );

        context.putResult(NAME, analysisReport);
        return analysisReport;
    }
}
