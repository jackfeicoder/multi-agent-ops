package com.example.agentops.entity;

import com.example.agentops.enums.AgentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(name = "ops_task_log")
public class OpsTaskLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long taskId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 64)
    private AgentType agentType;
    @Column(nullable = false, length = 256)
    private String stepName;
    @Lob
    private String input;
    @Lob
    private String output;
    private Boolean success;
    private LocalDateTime createdAt;
}
