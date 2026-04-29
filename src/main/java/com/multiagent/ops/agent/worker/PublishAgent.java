package com.multiagent.ops.agent.worker;

import com.multiagent.ops.agent.Agent;
import com.multiagent.ops.agent.AgentContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PublishAgent —— 模拟发布 Agent。
 * 根据决策结果执行模拟发布操作，生成发布记录。
 */
@Component
public class PublishAgent implements Agent {

    public static final String NAME = "PublishAgent";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String execute(AgentContext context) throws Exception {
        String decisionResult = context.getResult(DecisionAgent.NAME);
        String contentResult = context.getResult(ContentAgent.NAME);

        boolean approved = decisionResult != null && decisionResult.contains("已批准发布 ✅");

        String publishTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String publishResult;
        if (approved) {
            publishResult = "[发布执行报告]\n" +
                    "发布状态：模拟发布成功 ✅\n" +
                    "发布时间：" + publishTime + "\n\n" +
                    "发布详情：\n" +
                    "  - App 推送通知：已发送（预计送达率 92%）\n" +
                    "  - 首页 Banner：已上线（展示有效期至本周日 23:59）\n" +
                    "  - 消息中心：已推送（消息有效期 7 天）\n" +
                    "  - A/B 测试：已创建，实验 ID = EXP-" + context.getTaskId() + "-001\n\n" +
                    "内容摘要：" + (contentResult != null
                        ? contentResult.substring(0, Math.min(100, contentResult.length())) + "..."
                        : "N/A") + "\n\n" +
                    "后续跟进：请在发布后 24 小时查看转化数据报告。";
        } else {
            publishResult = "[发布执行报告]\n" +
                    "发布状态：已跳过（审核未通过）⏭️\n" +
                    "跳过时间：" + publishTime + "\n" +
                    "跳过原因：决策 Agent 判定暂缓发布，本次不执行发布操作。";
        }

        context.putResult(NAME, publishResult);
        return publishResult;
    }
}
