package com.multiagent.ops.agent;

import com.multiagent.ops.agent.worker.*;
import com.multiagent.ops.model.TaskLog;
import com.multiagent.ops.repository.TaskLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * SupervisorAgent —— 监督编排 Agent。
 * 负责理解任务目标、按序编排 Worker Agent 执行链路、记录每步日志并汇总最终结果。
 *
 * 执行顺序：DataAnalysisAgent → ContentAgent → ReviewAgent → DecisionAgent → PublishAgent
 */
@Component
public class SupervisorAgent {

    private static final Logger log = LoggerFactory.getLogger(SupervisorAgent.class);

    private final List<Agent> agentChain;
    private final TaskLogRepository taskLogRepository;

    public SupervisorAgent(
            DataAnalysisAgent dataAnalysisAgent,
            ContentAgent contentAgent,
            ReviewAgent reviewAgent,
            DecisionAgent decisionAgent,
            PublishAgent publishAgent,
            TaskLogRepository taskLogRepository) {
        this.agentChain = List.of(
                dataAnalysisAgent,
                contentAgent,
                reviewAgent,
                decisionAgent,
                publishAgent
        );
        this.taskLogRepository = taskLogRepository;
    }

    /**
     * 执行完整的多 Agent 协同运营流程。
     *
     * @param context 共享的 AgentContext
     * @return 汇总报告字符串
     */
    public String run(AgentContext context) {
        log.info("[Supervisor] 开始编排任务 ID={}，描述：{}", context.getTaskId(), context.getTaskDescription());

        for (Agent agent : agentChain) {
            String agentName = agent.getName();
            TaskLog taskLog = new TaskLog();
            taskLog.setTaskId(context.getTaskId());
            taskLog.setAgentName(agentName);
            taskLog.setStartTime(LocalDateTime.now());

            // 将前序所有结果作为本 Agent 的输入摘要
            taskLog.setInputData(buildInputSummary(context));

            try {
                log.info("[Supervisor] 调用 Agent：{}", agentName);
                String output = agent.execute(context);

                taskLog.setOutputData(output);
                taskLog.setStatus("SUCCESS");
                taskLog.setEndTime(LocalDateTime.now());
                taskLogRepository.save(taskLog);

                log.info("[Supervisor] Agent {} 执行成功", agentName);
            } catch (Exception e) {
                log.error("[Supervisor] Agent {} 执行失败：{}", agentName, e.getMessage(), e);

                taskLog.setStatus("FAILED");
                taskLog.setErrorMessage(e.getMessage());
                taskLog.setEndTime(LocalDateTime.now());
                taskLogRepository.save(taskLog);

                // 某个 Agent 失败时中止后续链路，返回错误汇总
                return buildFailureSummary(context, agentName, e.getMessage());
            }
        }

        return buildFinalSummary(context);
    }

    /**
     * 将当前 Context 中所有已有结果拼成输入摘要。
     */
    private String buildInputSummary(AgentContext context) {
        StringBuilder sb = new StringBuilder();
        sb.append("任务描述：").append(context.getTaskDescription()).append("\n");
        context.getAllResults().forEach((name, result) ->
                sb.append("[").append(name).append(" 输出摘要]：")
                  .append(result, 0, Math.min(200, result.length()))
                  .append("...\n")
        );
        return sb.toString();
    }

    /**
     * 汇总生成完整运营方案报告。
     */
    private String buildFinalSummary(AgentContext context) {
        StringBuilder summary = new StringBuilder();
        summary.append("========================================\n");
        summary.append("        多 Agent 运营方案汇总报告\n");
        summary.append("========================================\n");
        summary.append("任务 ID：").append(context.getTaskId()).append("\n");
        summary.append("任务描述：").append(context.getTaskDescription()).append("\n\n");

        for (Agent agent : agentChain) {
            String result = context.getResult(agent.getName());
            if (result != null) {
                summary.append("----------------------------------------\n");
                summary.append(result).append("\n\n");
            }
        }

        summary.append("========================================\n");
        summary.append("状态：全流程执行完成 ✅\n");
        summary.append("========================================\n");
        return summary.toString();
    }

    /**
     * 生成执行失败时的汇总报告。
     */
    private String buildFailureSummary(AgentContext context, String failedAgent, String errorMessage) {
        return "========================================\n" +
                "        多 Agent 运营方案汇总报告\n" +
                "========================================\n" +
                "任务 ID：" + context.getTaskId() + "\n" +
                "任务描述：" + context.getTaskDescription() + "\n\n" +
                "执行状态：失败 ❌\n" +
                "失败节点：" + failedAgent + "\n" +
                "失败原因：" + errorMessage + "\n" +
                "========================================\n";
    }
}
