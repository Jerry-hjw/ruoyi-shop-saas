package com.ruoyi.system.config;

import com.ruoyi.common.core.domain.entity.MerchantConfig;
import com.ruoyi.system.service.MerchantConfigService;
import com.ruoyi.util.AesUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
@PropertySource(value = {"classpath:application-${spring.profiles.active}.yml"})
public class DynamicRedisConnectionFactory {

    private final ConcurrentHashMap<String, RedisTemplate<String, Object>> templateCache
            = new ConcurrentHashMap<>();
    @Autowired
    private MerchantConfigService merchantConfigService;
    @Value("${spring.redis.timeout}")
    private Duration timeout;
    @Value("${ruoyi.aes.key}")
    private String KEY;

    /**
     * RedisTemplate
     */
    public RedisTemplate<String, Object> getTemplate() {
        String domainName = UserContext.get();
        if (domainName == null) {
            throw new IllegalStateException("Redis 不存在");
        }
        return templateCache.computeIfAbsent(domainName, this::buildTemplate);
    }

    private RedisTemplate<String, Object> buildTemplate(String domainName) {
        // 临时切换到默认数据源查询商户配置（merchant_config 表在主库中）
        String previousDataSource = DynamicDataSourceContextHolder.getDataSourceType();
        try {
            DynamicDataSourceContextHolder.clearDataSourceType();
            MerchantConfig config = merchantConfigService.selectMerchantConfigByDomainName(domainName);
            // 解密 Redis 密码
            String redisPwd = config.getRedisPwd();
            if (com.ruoyi.common.utils.StringUtils.isNotEmpty(redisPwd)) {
              redisPwd = AesUtil.aesDecodeStr(redisPwd, KEY);
            }
            config.setRedisPwd(redisPwd);
            if (config == null) {
                throw new RuntimeException(" [" + domainName + "] 不存在商户配置");
            }

            System.out.println("开始创建租户 [" + domainName + "] 的 Redis 连接...");
            System.out.println("Redis 配置: host=" + config.getRedisHost() + ", port=" + config.getRedisPort() + ", db=" + config.getRedisDbIndex());
            System.out.println("Redis 密码: " + config.getRedisPwd());
            System.out.println("连接超时时间: " + timeout);

            // 验证配置参数
            if (!StringUtils.hasText(config.getRedisHost())) {
                throw new RuntimeException("Redis host 不能为空");
            }
            if (!StringUtils.hasText(config.getRedisPort())) {
                throw new RuntimeException("Redis port 不能为空");
            }
            try {
                int port = Integer.parseInt(config.getRedisPort());
                if (port <= 0 || port > 65535) {
                    throw new RuntimeException("Redis port 必须在 1-65535 范围内");
                }
            } catch (NumberFormatException e) {
                throw new RuntimeException("Redis port 格式错误: " + config.getRedisPort());
            }

            JedisPoolConfig poolConfig = new JedisPoolConfig();
            poolConfig.setMaxTotal(20);
            poolConfig.setMaxIdle(5);
            poolConfig.setMinIdle(1);
            poolConfig.setTestOnBorrow(true);
            poolConfig.setTestOnReturn(false);
            poolConfig.setTestWhileIdle(true);
            poolConfig.setTimeBetweenEvictionRunsMillis(30000);
            poolConfig.setMinEvictableIdleTimeMillis(60000);

            RedisStandaloneConfiguration rsc = new RedisStandaloneConfiguration();
            rsc.setHostName(config.getRedisHost());
            rsc.setPort(Integer.parseInt(config.getRedisPort()));
            rsc.setDatabase(config.getRedisDbIndex());
            if (StringUtils.hasText(config.getRedisPwd())) {
                rsc.setPassword(RedisPassword.of(config.getRedisPwd()));
            }

            JedisClientConfiguration clientConfig = JedisClientConfiguration.builder()
                    .connectTimeout(timeout)
                    .readTimeout(timeout)
                    .usePooling()
                    .poolConfig(poolConfig)
                    .build();

            JedisConnectionFactory factory = new JedisConnectionFactory(rsc, clientConfig);
            factory.afterPropertiesSet();

            // 测试连接
            try {
                System.out.println("正在测试 Redis 连接...");
                org.springframework.data.redis.connection.RedisConnection connection = null;
                connection = factory.getConnection();
                if (connection == null) {
                    throw new RuntimeException("无法获取 Redis 连接");
                }
                String pingResult = connection.ping();
                System.out.println("租户 [" + domainName + "] 的 Redis 连接测试成功, ping 结果: " + pingResult);
            } catch (Exception e) {
                System.err.println("租户 [" + domainName + "] 的 Redis 连接测试失败: " + e.getMessage());
                System.err.println("错误类型: " + e.getClass().getName());
                e.printStackTrace();

                // 提供更详细的错误信息
                String errorMsg = "Redis 连接失败: " + e.getMessage() + "\n";
                errorMsg += "请检查以下配置:\n";
                errorMsg += "1. Redis 服务器地址: " + config.getRedisHost() + "\n";
                errorMsg += "2. Redis 端口: " + config.getRedisPort() + "\n";
                errorMsg += "3. Redis 数据库索引: " + config.getRedisDbIndex() + "\n";
                errorMsg += "4. Redis 密码: " + config.getRedisPwd()+ "\n";
                errorMsg += "5. 网络连接是否正常\n";
                errorMsg += "6. Redis 服务是否正在运行";

                throw new RuntimeException(errorMsg, e);
            }

            RedisTemplate<String, Object> template = new RedisTemplate<>();
            template.setConnectionFactory(factory);
            template.setKeySerializer(new StringRedisSerializer());
            template.setHashKeySerializer(new StringRedisSerializer());
            template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
            template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
            template.afterPropertiesSet();
            System.out.println("租户 [" + domainName + "] 的 RedisTemplate 创建成功");

            return template;
        } catch (Exception e) {
          throw new RuntimeException(e);
        } finally {
            // 恢复之前的数据源
            if (previousDataSource != null) {
                DynamicDataSourceContextHolder.setDataSourceType(previousDataSource);
            }
        }
    }

    public void evict(String domainName) {
        templateCache.remove(domainName);
    }
}
