package com.multiagent.ops.agent;

/**
 * 所有 Worker Agent 的公共接口。
 * 每个 Agent 接收共享的 AgentContext，执行自身职责后将结果写回 Context。
 */
public interface Agent {

    /**
     * 返回 Agent 的唯一名称，用于日志记录和结果存储。
     */
    String getName();

    /**
     * 执行 Agent 任务。
     *
     * @param context 共享的 AgentContext，包含前序 Agent 的结果
     * @return 本次执行的输出结果
     * @throws Exception 执行异常
     */
    String execute(AgentContext context) throws Exception;
}
