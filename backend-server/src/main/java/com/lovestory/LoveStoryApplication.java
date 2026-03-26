package com.lovestory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
/**
 * 文件总结：
 * Love Story 后端应用启动入口，启用Spring Boot自动配置与定时任务调度。
 */
public class LoveStoryApplication {
    /**
     * 启动后端服务进程。
     */
    public static void main(String[] args) {
        SpringApplication.run(LoveStoryApplication.class, args);
    }
}
