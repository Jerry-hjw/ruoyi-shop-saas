package com.ruoyi.system.service;

import com.ruoyi.system.config.DynamicDataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户数据源注册表。
 * 用户登录后调用 register() 动态添加其数据源（带 HikariCP 连接池）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSourceRegistry {

    private final DynamicDataSource dynamicDataSource;

    // key=__REDACTED_SECRET__, value=HikariDataSource
    public final Map<String, HikariDataSource> pool = new ConcurrentHashMap<>();

    /**
     * 注册用户数据源（幂等：已存在则跳过）
     *
     * @param userId   用户唯一标识（作为路由 key）
     * @param host     目标数据库主机
     * @param port     目标数据库端口
     * @param database 目标数据库名
     * @param username 数据库用户名
     * @param password 数据库密码
     */
    public synchronized void register(String userId,
                                      String host, int port, String database,
                                      String username, String password) {
        if (pool.containsKey(userId)) {
            log.debug("DataSource already registered for user: {}", userId);
            return;
        }

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(String.format(
                "jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=UTF-8" +
                "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai",
                host, port, database));
        cfg.setUsername(username);
        cfg.setPassword(password);
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setPoolName("HikariPool-" + userId);
        cfg.setMaximumPoolSize(5);
        cfg.setMinimumIdle(1);
        cfg.setConnectionTimeout(10_000);
        cfg.setIdleTimeout(300_000);
        cfg.setMaxLifetime(1_800_000);

        HikariDataSource ds = new HikariDataSource(cfg);
        pool.put(userId, ds);

        // 动态追加到 AbstractRoutingDataSource
        Map<Object, Object> targetDataSources = new ConcurrentHashMap<>(
                dynamicDataSource.getResolvedDataSources());
        targetDataSources.put(userId, ds);
        dynamicDataSource.setTargetDataSources(targetDataSources);
        dynamicDataSource.afterPropertiesSet();   // 触发重新解析

        log.info("DataSource registered: user={} db={}:{}/{}", userId, host, port, database);
    }

    /**
     * 用户登出时关闭连接池并注销（可选）
     */
    public synchronized void unregister(String userId) {
        HikariDataSource ds = pool.remove(userId);
        if (ds != null && !ds.isClosed()) {
            ds.close();
            log.info("DataSource closed for user: {}", userId);
        }
        Map<Object, Object> targetDataSources = new ConcurrentHashMap<>(
                dynamicDataSource.getResolvedDataSources());
        targetDataSources.remove(userId);
        dynamicDataSource.setTargetDataSources(targetDataSources);
        dynamicDataSource.afterPropertiesSet();
    }
}
