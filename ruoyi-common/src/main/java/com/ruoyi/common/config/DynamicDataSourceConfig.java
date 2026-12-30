package com.ruoyi.common.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 数据源配置：
 *   - defaultDataSource: 默认数据源，用于框架自身（如存储用户账号信息的库）
 *   - DynamicDataSource: 路由数据源，初始只有 default，运行时动态追加
 */
@Configuration
public class DynamicDataSourceConfig {

    /**
     * 默认数据源（存放系统账号信息，独立于业务库）
     * 配置来自 application.yml: spring.datasource.druid.master.*
     */
//    @Bean("defaultDataSource")
//    @ConfigurationProperties(prefix = "spring.datasource.druid.master")
//    public DataSource defaultDataSource() {
//        return new HikariDataSource(defaultHikariConfig());
//    }

    private HikariConfig defaultHikariConfig() {
        HikariConfig cfg = new HikariConfig();
        cfg.setPoolName("HikariPool-default");
        cfg.setMaximumPoolSize(10);
        return cfg;
    }

    /**
     * 动态路由数据源（Primary，MyBatis/JPA 默认使用这个）
     */
//    @Bean(name = "dynamicDataSource")
//    @Primary
//    public DynamicDataSource dynamicDataSource() {
//        DynamicDataSource ds = new DynamicDataSource();
//
//        // 默认数据源（ThreadLocal 为空时 fallback 用）
//        ds.setDefaultTargetDataSource(defaultDataSource());
//
//        // 初始目标表只有 default
//        HashMap<Object, Object> targets = new HashMap<>();
//        targets.put("default", defaultDataSource());
//        ds.setTargetDataSources(targets);
//        ds.afterPropertiesSet();
//
//        return ds;
//    }
}
