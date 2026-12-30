package com.ruoyi.framework.security.handle;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 认证失败处理类 返回未授权
 *
 * @author ruoyi
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -8970718410437077606L;

    private static final Logger log = LoggerFactory.getLogger(AuthenticationEntryPointImpl.class);

    @Value("${ruoyi.sso:false}")
    private boolean sso;

    @Autowired
    private TokenService tokenService;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        int code = HttpStatus.UNAUTHORIZED;
        String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
        this.urlRoute(request, response);
        if (sso) {
            this.addSSOAuthorizationHeader(request, response);
        }
        ServletUtils.renderString(response, JSON.toJSONString(AjaxResult.error(code, msg)));
    }

    /**
     * 路由跳转
     *
     * @param request
     * @param response
     * @throws IOException
     */
    private void urlRoute(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //如果跟请求为根目录则自动跳转到登录页面
        String url = request.getRequestURL().toString();
        String head = url.substring(0, url.indexOf("//") + 2);
        String serverName = request.getServerName();
        int port = request.getServerPort();
        String context = request.getContextPath();
        if (port != 80 && port != 443) {
            if (url.equals(head + serverName + ":" + port + context + "/")) {
                response.sendRedirect(url + "index.html");
                return;
            }
            //拦截文件的获取方法并且跳转到相应的url中
            String url2 = head + serverName + ":" + port + context;
            if (url.contains(Constants.RESOURCE_PREFIX + "/")) {
                response.sendRedirect(url2 + Constants.RESOURCE_PREFIX + "/getFile" + "?path=" + url.replace(url2, ""));
            }
        } else {
            if (url.equals(head + serverName + context + "/")) {
                response.sendRedirect(url + "index.html");
                return;
            }
            //拦截文件的获取方法并且跳转到相应的url中
            String url2 = head + serverName + context;
            if (url.contains(Constants.RESOURCE_PREFIX + "/")) {
                response.sendRedirect(url2 + Constants.RESOURCE_PREFIX + "/getFile" + "?path=" + url.replace(url2, ""));

            }
        }
    }

    /**
     * 添加SSO认证头信息
     *
     * @param request
     * @param response
     * @throws IOException
     */
    private void addSSOAuthorizationHeader(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String isLogin = (String) request.getSession().getAttribute("isLogin");
        if (!"true".equals(isLogin)) {
            String header = request.getHeader("Authorization");
            if (header == null || (!header.startsWith("Negotiate ") && !header.startsWith("Kerberos "))) {
                log.debug("Add header WWW-Authenticate:Negotiate to " + request.getRequestURL());
                response.addHeader("WWW-Authenticate", "Negotiate");
                response.setStatus(401);
                response.flushBuffer();
            } else {
                log.debug("Received Negotiate Header for request " + request.getRequestURL() + ": " + header);
                request.getSession().setAttribute("Authorization", header);
            }
        }
    }
}
