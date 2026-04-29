package com.example.agentops.entity;

import com.example.agentops.enums.TaskStatus;
import com.example.agentops.enums.TaskType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(name = "ops_task")
public class OpsTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 64)
    private TaskType taskType;
    @Column(nullable = false, length = 128)
    private String title;
    @Lob @Column(nullable = false)
    private String requirement;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32)
    private TaskStatus status;
    @Lob
    private String finalResult;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
