package com.ruoyi.system.service;

import com.ruoyi.system.config.DynamicRedisConnectionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisRegistry {
  @Autowired
  private DynamicRedisConnectionFactory redisConnectionFactory;

  public void cacheUserData(String domainName, Object value) {
    // 使用当前登录用户的 domainName 作为 key，缓存用户数据到 Redis 中
    redisConnectionFactory.getTemplate().opsForValue().set(domainName, value);
  }

  public Object getUserData(String domainName) {
    // 从 Redis 中获取当前登录用户的数据
    return redisConnectionFactory.getTemplate().opsForValue().get(domainName);
  }
}
