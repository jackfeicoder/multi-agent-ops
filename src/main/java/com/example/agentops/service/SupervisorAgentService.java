package com.example.agentops.service;

import com.example.agentops.entity.OpsTask;
import com.example.agentops.entity.OpsTaskLog;
import com.example.agentops.enums.AgentType;
import com.example.agentops.enums.TaskStatus;
import com.example.agentops.repository.OpsTaskLogRepository;
import com.example.agentops.repository.OpsTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupervisorAgentService {
    private final List<Agent> agents;
    private final OpsTaskRepository taskRepository;
    private final OpsTaskLogRepository logRepository;

    @Async("agentExecutor")
    public void runTask(Long taskId) {
        OpsTask task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("任务不存在: " + taskId));
        try {
            task.setStatus(TaskStatus.RUNNING);
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
            saveLog(taskId, AgentType.SUPERVISOR, "任务启动", task.getRequirement(), "Supervisor 开始拆解并调度任务", true);

            AgentContext context = AgentContext.builder()
                    .taskId(task.getId()).taskType(task.getTaskType()).title(task.getTitle()).requirement(task.getRequirement()).build();

            List<Agent> sortedAgents = agents.stream()
                    .filter(agent -> agent.type() != AgentType.SUPERVISOR)
                    .sorted(Comparator.comparingInt(agent -> order(agent.type())))
                    .toList();

            StringBuilder finalResult = new StringBuilder();
            finalResult.append("# 多 Agent 协同运营自动化执行结果\n\n")
                    .append("## 项目解决的核心痛点\n")
                    .append("传统运营流程中，数据分析、内容生成、合规审核、策略决策和发布执行依赖人工串联，存在效率低、流程割裂、结果不可追踪、重复劳动多等问题。\n\n")
                    .append("## 核心逻辑流\n")
                    .append("用户提交运营任务后，Supervisor Agent 进行任务理解和流程编排，多个业务 Agent 依次执行，形成 数据分析 → 内容生成 → 合规审核 → 策略决策 → 模拟发布 → 结果汇总 的长链式多 Agent 协作流程。\n\n")
                    .append("任务标题：").append(task.getTitle()).append("\n\n")
                    .append("任务需求：").append(task.getRequirement()).append("\n\n");

            for (Agent agent : sortedAgents) {
                AgentResult result = agent.execute(context);
                saveLog(taskId, agent.type(), result.getStepName(), context.getMemory().toString(), result.getOutput(), result.isSuccess());
                if (!result.isSuccess()) throw new RuntimeException("Agent 执行失败: " + agent.type());
                finalResult.append("## ").append(agent.type()).append("\n").append(result.getOutput()).append("\n\n");
            }

            saveLog(taskId, AgentType.SUPERVISOR, "任务完成", "全部 Agent 输出", "Supervisor 汇总结果并结束任务", true);
            task.setStatus(TaskStatus.SUCCESS);
            task.setFinalResult(finalResult.toString());
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
        } catch (Exception e) {
            log.error("任务执行失败 taskId={}", taskId, e);
            task.setStatus(TaskStatus.FAILED);
            task.setFinalResult("任务执行失败：" + e.getMessage());
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
            saveLog(taskId, AgentType.SUPERVISOR, "任务失败", task.getRequirement(), e.getMessage(), false);
        }
    }

    private int order(AgentType type) {
        return switch (type) {
            case DATA_ANALYSIS -> 1;
            case CONTENT -> 2;
            case REVIEW -> 3;
            case DECISION -> 4;
            case PUBLISH -> 5;
            default -> 99;
        };
    }

    private void saveLog(Long taskId, AgentType agentType, String stepName, String input, String output, boolean success) {
        OpsTaskLog log = new OpsTaskLog();
        log.setTaskId(taskId);
        log.setAgentType(agentType);
        log.setStepName(stepName);
        log.setInput(input);
        log.setOutput(output);
        log.setSuccess(success);
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }
}
