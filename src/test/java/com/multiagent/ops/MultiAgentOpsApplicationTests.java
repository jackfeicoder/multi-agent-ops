package com.multiagent.ops;

import com.multiagent.ops.agent.AgentContext;
import com.multiagent.ops.agent.SupervisorAgent;
import com.multiagent.ops.agent.worker.*;
import com.multiagent.ops.model.OpsTask;
import com.multiagent.ops.model.TaskLog;
import com.multiagent.ops.repository.OpsTaskRepository;
import com.multiagent.ops.repository.TaskLogRepository;
import com.multiagent.ops.service.OpsTaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MultiAgentOpsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OpsTaskService opsTaskService;

    @Autowired
    private OpsTaskRepository opsTaskRepository;

    @Autowired
    private TaskLogRepository taskLogRepository;

    @Autowired
    private DataAnalysisAgent dataAnalysisAgent;

    @Autowired
    private ContentAgent contentAgent;

    @Autowired
    private ReviewAgent reviewAgent;

    @Autowired
    private DecisionAgent decisionAgent;

    @Autowired
    private PublishAgent publishAgent;

    @Autowired
    private SupervisorAgent supervisorAgent;

    // -----------------------------------------------------------------------
    // AgentContext Tests
    // -----------------------------------------------------------------------

    @Test
    void agentContext_storesAndRetrievesResults() {
        AgentContext context = new AgentContext(1L, "测试任务");
        context.putResult("AgentA", "resultA");
        context.putResult("AgentB", "resultB");

        assertThat(context.getResult("AgentA")).isEqualTo("resultA");
        assertThat(context.getResult("AgentB")).isEqualTo("resultB");
        assertThat(context.getResult("AgentC")).isNull();
        assertThat(context.getAllResults()).hasSize(2);
    }

    // -----------------------------------------------------------------------
    // Worker Agent Tests
    // -----------------------------------------------------------------------

    @Test
    void dataAnalysisAgent_returnsAnalysisReport() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        String result = dataAnalysisAgent.execute(context);

        assertThat(result).contains("数据分析报告");
        assertThat(result).contains("推广新用户活动");
        assertThat(context.getResult(DataAnalysisAgent.NAME)).isEqualTo(result);
    }

    @Test
    void contentAgent_generatesContent() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        dataAnalysisAgent.execute(context);
        String result = contentAgent.execute(context);

        assertThat(result).contains("运营内容方案");
        assertThat(result).contains("标题");
        assertThat(context.getResult(ContentAgent.NAME)).isEqualTo(result);
    }

    @Test
    void reviewAgent_approvesCompliantContent() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        dataAnalysisAgent.execute(context);
        contentAgent.execute(context);
        String result = reviewAgent.execute(context);

        assertThat(result).contains("合规审核报告");
        assertThat(result).contains("通过 ✅");
    }

    @Test
    void reviewAgent_rejectsContentWithSensitiveKeywords() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        // 手动注入含违禁词的内容
        context.putResult(ContentAgent.NAME, "绝对第一的优惠活动，100%无风险！");
        String result = reviewAgent.execute(context);

        assertThat(result).contains("不通过 ❌");
        assertThat(result).contains("绝对第一");
    }

    @Test
    void decisionAgent_approvesWhenReviewPassed() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        dataAnalysisAgent.execute(context);
        contentAgent.execute(context);
        reviewAgent.execute(context);
        String result = decisionAgent.execute(context);

        assertThat(result).contains("策略决策报告");
        assertThat(result).contains("已批准发布 ✅");
    }

    @Test
    void publishAgent_publishesWhenApproved() throws Exception {
        AgentContext context = new AgentContext(1L, "推广新用户活动");
        dataAnalysisAgent.execute(context);
        contentAgent.execute(context);
        reviewAgent.execute(context);
        decisionAgent.execute(context);
        String result = publishAgent.execute(context);

        assertThat(result).contains("发布执行报告");
        assertThat(result).contains("模拟发布成功 ✅");
    }

    // -----------------------------------------------------------------------
    // SupervisorAgent Integration Test
    // -----------------------------------------------------------------------

    @Test
    void supervisorAgent_runsFullChain() {
        OpsTask task = opsTaskService.createTask("测试任务", "推广新用户春节活动");
        AgentContext context = new AgentContext(task.getId(), task.getDescription());

        String summary = supervisorAgent.run(context);

        assertThat(summary).contains("多 Agent 运营方案汇总报告");
        assertThat(summary).contains("全流程执行完成 ✅");

        // All 5 agent logs should be saved
        List<TaskLog> logs = taskLogRepository.findByTaskIdOrderByStartTimeAsc(task.getId());
        assertThat(logs).hasSize(5);
        assertThat(logs).allMatch(l -> "SUCCESS".equals(l.getStatus()));
    }

    // -----------------------------------------------------------------------
    // Service Tests
    // -----------------------------------------------------------------------

    @Test
    void opsTaskService_createTask_savesTask() {
        OpsTask task = opsTaskService.createTask("促销活动", "双十一大促活动运营方案");
        assertThat(task.getId()).isNotNull();
        assertThat(task.getStatus()).isEqualTo("PENDING");
        assertThat(opsTaskRepository.findById(task.getId())).isPresent();
    }

    // -----------------------------------------------------------------------
    // REST API Tests
    // -----------------------------------------------------------------------

    @Test
    void healthEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/api/tasks/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void submitTask_returns202() throws Exception {
        String body = """
                {
                    "title": "春节促销活动",
                    "description": "策划春节期间新老用户促销活动方案"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void submitTask_withBlankTitle_returns400() throws Exception {
        String body = """
                {
                    "title": "",
                    "description": "有效描述"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTask_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listTasks_returnsOk() throws Exception {
        opsTaskService.createTask("任务1", "描述1");
        opsTaskService.createTask("任务2", "描述2");

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    void getTaskLogs_returnsEmptyWhenNoLogs() throws Exception {
        OpsTask task = opsTaskService.createTask("任务X", "测试日志查询");

        mockMvc.perform(get("/api/tasks/" + task.getId() + "/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
