package com.ruoyi.framework.config;

import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.core.redis.RedisHelper;
import com.ruoyi.common.core.redis.redisson.RedissonHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 公共配置
 * 1.开启注解式的定时任务
 * 2.开启注解式的aop
 *
 * @author yuelong.liang
 */
@Configuration
@EnableScheduling
public class CommonConfiguration {

	@Autowired
	private RedissonHelper lockManager;

	@Value("${spring.redis.lock.expires:600}")
	private Integer expiresTime;

	@Bean
	public CacheUtil cacheUtil() {
		CacheUtil.setLockManager(this.lockManager);
		CacheUtil.setExpiresTime(expiresTime);
		return CacheUtil.getInstance();
	}

}
