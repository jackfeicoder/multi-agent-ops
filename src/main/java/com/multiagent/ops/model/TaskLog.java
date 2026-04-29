package com.multiagent.ops.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "task_log")
public class TaskLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的运营任务 ID
     */
    @Column(nullable = false)
    private Long taskId;

    /**
     * 执行该步骤的 Agent 名称
     */
    @Column(nullable = false)
    private String agentName;

    /**
     * Agent 的输入内容
     */
    @Column(columnDefinition = "TEXT")
    private String inputData;

    /**
     * Agent 的输出内容
     */
    @Column(columnDefinition = "TEXT")
    private String outputData;

    /**
     * 执行状态：SUCCESS / FAILED
     */
    @Column(nullable = false)
    private String status;

    /**
     * 错误信息（执行失败时填写）
     */
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Agent 执行开始时间
     */
    private LocalDateTime startTime;

    /**
     * Agent 执行结束时间
     */
    private LocalDateTime endTime;

    @PrePersist
    protected void onCreate() {
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }
}
