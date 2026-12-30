package com.ruoyi.system.config;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.filter.JwtAuthFilter;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


@Component
public class UserContextInterceptor implements HandlerInterceptor {
  @Autowired
  private JwtAuthFilter filter;
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
      String token = filter.extractToken(request);
      if (StringUtils.isNotNull(token)) {
        try {
          Claims claims = filter.parseToken(token);
          if (claims != null) {
            Object domainNameObj = claims.get("domainName");
            if (domainNameObj != null) {
              String domainName = domainNameObj.toString();
              UserContext.set(domainName);
              return true;
            }
          }
        } catch (Exception e) {
          System.out.println("解析Token失败: " + e.getMessage());
        }
      }
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
