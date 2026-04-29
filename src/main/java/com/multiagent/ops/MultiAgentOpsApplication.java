package com.multiagent.ops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MultiAgentOpsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiAgentOpsApplication.class, args);
    }
}
