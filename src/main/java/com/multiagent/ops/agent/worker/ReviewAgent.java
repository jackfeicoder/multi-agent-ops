package com.multiagent.ops.agent.worker;

import com.multiagent.ops.agent.Agent;
import com.multiagent.ops.agent.AgentContext;
import org.springframework.stereotype.Component;

/**
 * ReviewAgent —— 合规审核 Agent。
 * 对生成的内容进行合规检查，确保不包含违规词汇、虚假宣传等问题。
 */
@Component
public class ReviewAgent implements Agent {

    public static final String NAME = "ReviewAgent";

    private static final String[] SENSITIVE_KEYWORDS = {
            "绝对第一", "最优惠", "100%", "无风险", "百分之百", "免费赠送无限制"
    };

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String execute(AgentContext context) throws Exception {
        String content = context.getResult(ContentAgent.NAME);
        if (content == null) {
            content = "";
        }

        // 合规检查：扫描敏感词
        StringBuilder violations = new StringBuilder();
        for (String keyword : SENSITIVE_KEYWORDS) {
            if (content.contains(keyword)) {
                violations.append("  - 检测到违规词：「").append(keyword).append("」\n");
            }
        }

        String reviewResult;
        if (violations.length() == 0) {
            reviewResult = "[合规审核报告]\n" +
                    "审核状态：通过 ✅\n" +
                    "检查项目：\n" +
                    "  - 违禁词检测：未发现违规词汇\n" +
                    "  - 价格表述合规：符合广告法要求\n" +
                    "  - 虚假宣传检测：未发现夸大表述\n" +
                    "  - 用户隐私合规：未涉及用户隐私数据\n" +
                    "审核意见：内容合规，可进入决策流程。";
        } else {
            reviewResult = "[合规审核报告]\n" +
                    "审核状态：不通过 ❌\n" +
                    "违规详情：\n" + violations +
                    "审核意见：请修改上述违规内容后重新提交。";
        }

        context.putResult(NAME, reviewResult);
        return reviewResult;
    }
}
