package com.multiagent.ops.agent;

import java.util.HashMap;
import java.util.Map;

/**
 * AgentContext 用于在多个 Agent 之间共享上下文、传递中间结果。
 * 每次运营任务启动时创建一个 AgentContext 实例，贯穿整条执行链路。
 */
public class AgentContext {

    private final Long taskId;
    private final String taskDescription;
    private final Map<String, String> results = new HashMap<>();

    public AgentContext(Long taskId, String taskDescription) {
        this.taskId = taskId;
        this.taskDescription = taskDescription;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    /**
     * 存储某个 Agent 的中间结果。
     *
     * @param agentName Agent 名称
     * @param result    该 Agent 的输出结果
     */
    public void putResult(String agentName, String result) {
        results.put(agentName, result);
    }

    /**
     * 获取某个 Agent 已存储的结果。
     *
     * @param agentName Agent 名称
     * @return 结果字符串，若不存在则返回 null
     */
    public String getResult(String agentName) {
        return results.get(agentName);
    }

    /**
     * 获取所有已存储的中间结果（只读视图）。
     */
    public Map<String, String> getAllResults() {
        return Map.copyOf(results);
    }
}
