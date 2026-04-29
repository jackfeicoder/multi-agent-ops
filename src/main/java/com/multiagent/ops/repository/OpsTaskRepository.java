package com.multiagent.ops.repository;

import com.multiagent.ops.model.OpsTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OpsTaskRepository extends JpaRepository<OpsTask, Long> {

    List<OpsTask> findByStatusOrderByCreatedAtDesc(String status);
}
