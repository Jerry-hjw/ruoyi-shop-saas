package com.ruoyi.framework.security.handle;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.config.DynamicDataSourceContextHolder;
import com.ruoyi.system.config.UserContext;
import com.ruoyi.system.filter.JwtAuthFilter;
import com.ruoyi.system.service.DataSourceRegistry;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户退出登录时清除租户线程上下文
 *
 * @author ruoyi
 */
@Component
public class TenantLogoutHandler implements LogoutHandler
{
    private static final Logger logger = LoggerFactory.getLogger(TenantLogoutHandler.class);

    @Autowired
    private DataSourceRegistry dataSourceRegistry;

    @Autowired
    private JwtAuthFilter filter;

  @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
    {
      String token = filter.extractToken(request);
      String domainName = null;
      if (StringUtils.isNotEmpty(token)) {
        try {
          Claims claims = filter.parseToken(token);
          if (claims != null) {
            Object domainNameObj = claims.get("domainName");
            if (domainNameObj != null) {
              domainName = domainNameObj.toString();
            }
          }
        } catch (Exception e) {
          logger.warn("解析Token失败: {}", e.getMessage());
        }
      }
      if (domainName == null) {
        logger.warn("用户退出登录,该用户并非租户");
        return;
      }
      // 清除该用户的Redis
      UserContext.clear();
      // 清除属于该用户的租户线程上下文
      dataSourceRegistry.unregister(domainName);
      DynamicDataSourceContextHolder.clearDataSourceType();
      logger.info("用户 {} 退出登录，已清除该用户上下文和redis", domainName);
    }
}
