package com.example.agentops.repository;
import com.example.agentops.entity.OpsTaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OpsTaskLogRepository extends JpaRepository<OpsTaskLog, Long> {
    List<OpsTaskLog> findByTaskIdOrderByCreatedAtAsc(Long taskId);
}
