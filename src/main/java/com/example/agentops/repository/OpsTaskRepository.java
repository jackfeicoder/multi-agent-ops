package com.example.agentops.repository;
import com.example.agentops.entity.OpsTask;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OpsTaskRepository extends JpaRepository<OpsTask, Long> {}
