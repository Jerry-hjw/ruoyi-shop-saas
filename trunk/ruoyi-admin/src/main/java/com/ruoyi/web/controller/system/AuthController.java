package com.ruoyi.web.controller.system;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginBody;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysLoginService;
import com.ruoyi.system.config.DynamicDataSourceContextHolder;
import com.ruoyi.system.config.UserContext;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.DataSourceRegistry;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.MerchantConfigService;
import com.ruoyi.system.service.RedisRegistry;
import com.ruoyi.util.AesUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.slf4j.LoggerFactory;
import java.util.Date;
import java.util.Map;

/**
 * 登录接口：验证账号 → 返回 JWT（内含 userId）
 * 前端后续每次请求带上 Authorization: Bearer <token>
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AuthController {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(AuthController.class);

    // 令牌秘钥
    @Value("${token.secret:abcdefghijklmnopqrstuvwxyz}")
    private String secret;
    private static final long JWT_EXPIRY  = 8 * 3600 * 1000L;  // 8小时

    private final MerchantConfigService merchantConfigService;
    private final SysLoginService loginService;
    private final ISysConfigService sysConfigService;
    private final DataSourceRegistry registry;
    private final RedisRegistry redisRegistry;
    @Value("${ruoyi.aes.key}")
    private String KEY;

    @PostMapping("/merchantLogin")
    public AjaxResult login(@RequestBody LoginBody loginBody) {
        SysConfig sysConfig = sysConfigService.selectSysConfigByKey(SystemConfigConstant.IS_OPEN_LOGIN_QRCODE);
        // 取不到配置 默認開啟二維碼
        boolean isOpenQrcode;
        if (sysConfig == null) {
          isOpenQrcode = true;
        } else {
          isOpenQrcode = StringUtils.isBlank(sysConfig.getConfigValue()) || Boolean.parseBoolean(sysConfig.getConfigValue());
        }
        // 数据库密码解密
        try {
          String dbPwd = loginBody.getDbPwd();
          if (StringUtils.isNotEmpty(dbPwd)) {
            dbPwd = AesUtil.aesDecodeStr(dbPwd, KEY);
          }
          loginBody.setDbPwd(dbPwd);
        } catch (Exception ex) {
          return AjaxResult.error("数据库密码解密失败: " + ex.getMessage());
        }

        // 1. 设置 UserContext，用于 DynamicRedisConnectionFactory 获取租户 Redis 配置
        UserContext.set(loginBody.getDomainName());
        // 测试连接租户 Redis（触发 DynamicRedisConnectionFactory 创建 RedisTemplate）
        try {
          redisRegistry.cacheUserData(loginBody.getDomainName(), loginBody);
          log.info("储存租户 {} 的 Redis成功", loginBody.getDomainName());
        } catch (Exception e) {
          log.error("储存租户 {} 的 Redis失败: {}", loginBody.getDomainName(), e.getMessage());
        }

        // 2. 注册数据源（也可在 JwtAuthFilter 里懒加载）
        registry.register(loginBody.getDomainName(),
                loginBody.getDbHost(), Integer.parseInt(loginBody.getDbPort()),
                loginBody.getDbName(), loginBody.getDbUser(), loginBody.getDbPwd());
        // 将 domainName 写入 ThreadLocal，后续 AbstractRoutingDataSource 据此路由
        DynamicDataSourceContextHolder.setDataSourceType(loginBody.getDomainName());
        log.info("已切换到租户 {} 的数据源和Redis", loginBody.getDomainName());

        // 3. 验证系统账号（存储在默认数据源）
        Map<String, Object> claims = loginService.merchantLogin(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
          loginBody.getUuid(), isOpenQrcode);
        claims.put("domainName",  loginBody.getDomainName());

        // 4. 签发 JWT
        String token = Jwts.builder()
                .setSubject(loginBody.getDomainName())
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRY))
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
        AjaxResult ajax = AjaxResult.success();
        ajax.put(Constants.TOKEN, token);
        ajax.put("domainName", loginBody.getDomainName());
        return ajax;
    }

    @PostMapping("/merchantLogout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String bearer) {
        // 可选：注销数据源（关闭连接池）
        String userId = extractUserId(bearer);
        registry.unregister(userId);
        return ResponseEntity.ok().build();
    }

    private String extractUserId(String bearer) {
        String token = bearer.replace("Bearer ", "");
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token).getBody().getSubject();
    }
}
