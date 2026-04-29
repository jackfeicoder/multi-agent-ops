package com.multiagent.ops.agent.worker;

import com.multiagent.ops.agent.Agent;
import com.multiagent.ops.agent.AgentContext;
import org.springframework.stereotype.Component;

/**
 * ContentAgent —— 内容生成 Agent。
 * 根据数据分析结果生成运营内容文案，包括标题、正文和 CTA。
 */
@Component
public class ContentAgent implements Agent {

    public static final String NAME = "ContentAgent";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String execute(AgentContext context) throws Exception {
        String analysisResult = context.getResult(DataAnalysisAgent.NAME);
        String taskDescription = context.getTaskDescription();

        // 基于数据分析结果生成运营内容
        String content = String.format(
                "[运营内容方案]\n" +
                "任务背景：%s\n\n" +
                "数据依据摘要：%s\n\n" +
                "生成内容：\n" +
                "  【标题】限时福利来袭！专属优惠等你来抢\n" +
                "  【正文】亲爱的用户，为感谢您的长期支持，我们特别推出限时专属优惠活动。\n" +
                "          活动时间：即日起至本周日23:59\n" +
                "          优惠内容：全场8折 + 新品首单立减20元\n" +
                "          参与方式：点击下方按钮，立即参与\n" +
                "  【CTA】立即参与活动 →\n" +
                "  【渠道建议】推送通知 + 首页 Banner + 消息中心",
                taskDescription,
                analysisResult != null ? analysisResult.substring(0, Math.min(100, analysisResult.length())) + "..." : "N/A"
        );

        context.putResult(NAME, content);
        return content;
    }
}
