package com.multiagent.ops.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "ops_task")
public class OpsTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务标题
     */
    @Column(nullable = false)
    private String title;

    /**
     * 任务描述/需求输入
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    /**
     * 任务状态：PENDING / RUNNING / COMPLETED / FAILED
     */
    @Column(nullable = false)
    private String status;

    /**
     * 最终汇总结果（由 Supervisor Agent 生成）
     */
    @Column(columnDefinition = "TEXT")
    private String summaryResult;

    /**
     * 任务创建时间
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * 任务更新时间
     */
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
