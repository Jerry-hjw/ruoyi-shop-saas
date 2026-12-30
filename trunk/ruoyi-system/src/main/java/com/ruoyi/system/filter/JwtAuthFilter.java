package com.ruoyi.system.filter;

import com.ruoyi.common.core.domain.entity.MerchantConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.DataSourceRegistry;
import com.ruoyi.system.service.MerchantConfigService;
import com.ruoyi.system.config.DynamicDataSourceContextHolder;
import com.ruoyi.system.config.UserContext;
import com.ruoyi.util.AesUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 过滤器：解析 token → 获取用户数据库配置 → 注册数据源 → 写入 ThreadLocal
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    // 令牌秘钥
    @Value("${token.secret:abcdefghijklmnopqrstuvwxyz}")
    private String secret;

    @Autowired
    private MerchantConfigService merchantConfigService;
    @Autowired
    private DataSourceRegistry registry;
    @Value("${ruoyi.aes.key}")
    private String KEY;

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String token = extractToken(req);
        if (token != null) {
            try {
                Claims claims = parseToken(token);
                String domainName = claims.get("domainName").toString();
                if (domainName != null) {
                    // 若无数据源则从系统库查询该用户的数据库配置
                    MerchantConfig merchantConfig = merchantConfigService.selectMerchantConfigByDomainName(domainName);
                    if (merchantConfig != null) {
                      // 设置 UserContext，用于 DynamicRedisConnectionFactory 获取租户 Redis 配置
                      UserContext.set(domainName);
                      // 数据库密码解密
                      try {
                        String dbPwd = merchantConfig.getDbPwd();
                        if (StringUtils.isNotEmpty(dbPwd)) {
                          dbPwd = AesUtil.aesDecodeStr(dbPwd, KEY);
                        }
                        merchantConfig.setDbPwd(dbPwd);
                      } catch (Exception ex) {
                        logger.error("数据库密码解密失败: " + ex.getMessage());
                        return;
                      }
                      // 动态注册该用户的数据源
                      registry.register(domainName,
                        merchantConfig.getDbHost(), Integer.parseInt(merchantConfig.getDbPort()),
                        merchantConfig.getDbName(), merchantConfig.getDbUser(), merchantConfig.getDbPwd());

                      // 将 domainName 写入 ThreadLocal
                      DynamicDataSourceContextHolder.setDataSourceType(domainName);
                      System.out.println("已切换到租户 " + domainName + " 的数据源和Redis");
                    } else {
                      log.warn("未找到域名 {} 对应的商户配置", domainName);
                    }
                } else {
                    log.warn("并非商户登录");
                    return;
                }
            } catch (Exception e) {
                log.warn("JWT validation failed: {}", e.getMessage());
            }
        }

        try {
            chain.doFilter(req, res);
        } finally {
            // 请求结束，必须清除 ThreadLocal，防止线程池复用时数据源错乱
          DynamicDataSourceContextHolder.clearDataSourceType();
          UserContext.clear();
        }
    }

    public String extractToken(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    public Claims parseToken(String token) {
      return Jwts.parser()
        .setSigningKey(secret)
        .parseClaimsJws(token)
        .getBody();
    }
}
