package com.multiagent.ops.service;

import com.multiagent.ops.agent.AgentContext;
import com.multiagent.ops.agent.SupervisorAgent;
import com.multiagent.ops.model.OpsTask;
import com.multiagent.ops.model.TaskLog;
import com.multiagent.ops.repository.OpsTaskRepository;
import com.multiagent.ops.repository.TaskLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * OpsTaskService —— 运营任务服务。
 * 负责任务的创建、异步执行触发和查询。
 */
@Service
public class OpsTaskService {

    private static final Logger log = LoggerFactory.getLogger(OpsTaskService.class);

    private final OpsTaskRepository opsTaskRepository;
    private final TaskLogRepository taskLogRepository;
    private final SupervisorAgent supervisorAgent;

    public OpsTaskService(OpsTaskRepository opsTaskRepository,
                          TaskLogRepository taskLogRepository,
                          SupervisorAgent supervisorAgent) {
        this.opsTaskRepository = opsTaskRepository;
        this.taskLogRepository = taskLogRepository;
        this.supervisorAgent = supervisorAgent;
    }

    /**
     * 创建并持久化一个运营任务（状态为 PENDING）。
     *
     * @param title       任务标题
     * @param description 任务描述/需求输入
     * @return 已保存的 OpsTask
     */
    @Transactional
    public OpsTask createTask(String title, String description) {
        OpsTask task = new OpsTask();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus("PENDING");
        OpsTask saved = opsTaskRepository.save(task);
        log.info("运营任务已创建，ID={}", saved.getId());
        return saved;
    }

    /**
     * 异步执行运营任务。由 Spring @Async 通过 opsTaskExecutor 线程池调度。
     *
     * @param taskId 要执行的任务 ID
     */
    @Async("opsTaskExecutor")
    @Transactional
    public void executeTaskAsync(Long taskId) {
        OpsTask task = opsTaskRepository.findById(taskId).orElse(null);
        if (task == null) {
            log.warn("任务不存在，ID={}", taskId);
            return;
        }

        // 标记为运行中
        task.setStatus("RUNNING");
        opsTaskRepository.save(task);

        AgentContext context = new AgentContext(taskId, task.getDescription());

        try {
            String summary = supervisorAgent.run(context);

            task.setStatus("COMPLETED");
            task.setSummaryResult(summary);
            opsTaskRepository.save(task);
            log.info("运营任务执行完成，ID={}", taskId);
        } catch (Exception e) {
            log.error("运营任务执行异常，ID={}，原因：{}", taskId, e.getMessage(), e);
            task.setStatus("FAILED");
            task.setSummaryResult("任务执行失败：" + e.getMessage());
            opsTaskRepository.save(task);
        }
    }

    /**
     * 查询所有任务列表。
     */
    public List<OpsTask> listAllTasks() {
        return opsTaskRepository.findAll();
    }

    /**
     * 根据 ID 查询任务详情。
     */
    public Optional<OpsTask> getTaskById(Long id) {
        return opsTaskRepository.findById(id);
    }

    /**
     * 根据任务 ID 查询该任务的所有执行日志。
     */
    public List<TaskLog> getTaskLogs(Long taskId) {
        return taskLogRepository.findByTaskIdOrderByStartTimeAsc(taskId);
    }
}
