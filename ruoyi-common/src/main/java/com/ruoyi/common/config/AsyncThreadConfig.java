package com.ruoyi.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步线程池配置
 */
@Configuration
@EnableAsync // 开启Spring异步注解
public class AsyncThreadConfig {
  @Value("${async.thread.core-pool-size}")
  private int corePoolSize;

  @Value("${async.thread.max-pool-size}")
  private int maxPoolSize;

  @Value("${async.thread.queue-capacity}")
  private int queueCapacity;

  @Bean("sqlExecuteExecutor") // 自定义线程池名称
  public Executor sqlExecuteExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    // 核心配置（从yml读取，也可直接写死）
    executor.setCorePoolSize(corePoolSize);
    executor.setMaxPoolSize(maxPoolSize);
    executor.setQueueCapacity(queueCapacity);
    // 线程名称前缀（方便日志排查）
    executor.setThreadNamePrefix("sql-execute-thread-");
    // 拒绝策略：队列满时丢弃最老任务
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
    executor.initialize();

    // 包装执行器以传播SecurityContext
    return new DelegatingSecurityContextExecutor(executor);
  }

}
