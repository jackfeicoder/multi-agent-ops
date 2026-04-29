# 多 Agent 协同运营自动化系统

这是一个基于 Spring Boot 3 + Java 17 的多 Agent 协同运营自动化系统 MVP。

## 项目解决的核心痛点

传统运营流程中，数据分析、内容生成、合规审核、策略决策和发布执行通常依赖人工串联，存在流程割裂、响应慢、结果不可追踪、重复劳动多等问题。本项目通过多 Agent 协同方式，将复杂运营任务拆解为多个可执行子任务，实现从需求输入到内容产出、审核决策、模拟发布的自动化闭环。

## 核心逻辑流

用户提交运营任务后，Supervisor Agent 负责理解任务目标并进行流程编排，将任务依次分发给 DataAnalysisAgent、ContentAgent、ReviewAgent、DecisionAgent 和 PublishAgent。

执行链路：

```text
用户需求输入
  ↓
SupervisorAgent 任务拆解与编排
  ↓
DataAnalysisAgent 数据分析
  ↓
ContentAgent 内容生成
  ↓
ReviewAgent 合规审核
  ↓
DecisionAgent 策略决策
  ↓
PublishAgent 模拟发布
  ↓
SupervisorAgent 结果汇总
```

该系统包含长链式任务处理和多 Agent 协作。各 Agent 通过 AgentContext 共享中间结果，后续 Agent 可以基于前序 Agent 的输出继续处理，最终形成完整运营方案。

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- H2 Database
- Lombok
- Maven

## 启动方式

```bash
mvn spring-boot:run
```

启动后访问：

```text
http://localhost:8080
```

H2 控制台：

```text
http://localhost:8080/h2-console
```

登录参数：

```text
JDBC URL: jdbc:h2:mem:agentops
Username: sa
Password: 留空
```

## 测试接口

### 创建任务

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "taskType": "CONTENT_OPERATION",
    "title": "为知识库产品生成一套拉新运营方案",
    "requirement": "请围绕一个基于 RAG 的智能问答知识库产品，生成内容运营方案、审核方案、发布策略和后续数据观察指标。"
  }'
```

### 查询任务详情

```bash
curl http://localhost:8080/api/tasks/1
```

### 查询任务列表

```bash
curl http://localhost:8080/api/tasks
```

## 简历描述

基于 Spring Boot 设计并实现多 Agent 协同运营自动化系统，解决传统运营流程中数据分析、内容生成、审核决策和发布执行依赖人工串联、效率低、过程不可追踪的问题。系统采用 Supervisor + Worker Agent 架构，由 Supervisor Agent 负责任务理解、流程编排和结果汇总，多个业务 Agent 依次完成数据分析、内容生成、合规审核、策略决策和模拟发布，形成“需求输入 → 多 Agent 协作 → 长链式任务处理 → 结果汇总”的自动化运营闭环。通过 AgentContext 实现上下文记忆和中间结果传递，并记录每个 Agent 的输入、输出和执行状态，提升运营任务的自动化程度、可追踪性和可扩展性。
