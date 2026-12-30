package com.ruoyi.framework.web.service;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.CustomException;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.exception.user.UserPasswordNotMatchException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.kerberos.KerberosUtils;
import com.ruoyi.framework.config.CustomerKerberosTicketValidator;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.codec.Base64;
import org.springframework.security.kerberos.authentication.KerberosTicketValidation;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import sun.security.action.GetPropertyAction;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.security.AccessController;
import java.util.Map;

/**
 * 登录校验方法
 *
 * @author ruoyi
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SysLoginService {

    private static final Logger log = LoggerFactory.getLogger(SysLoginService.class);
    // application.yml
    @Value("${kerberos.service-principal:HTTP/__REDACTED_EMAIL__}")
    private String servicePrincipal;

    @Value("${kerberos.keytab-location:C:/keytab/all.keytab}")
    private String keyTabLocation;

    @Value("${kerberos.configDir}")
    private String configDir;

    private final TokenService tokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private SystemCacheManager systemCacheManager;

    @Resource
    private UserDetailsServiceImpl userDetailsService;

//    @Resource
//    private CustomerKerberosTicketValidator customerKerberosTicketValidator;

//    @Resource
//    private CemeteryJaasKerberosTicketValidator cemeteryJaasKerberosTicketValidator;

    /**
     * 登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid, boolean isOpenQrcode) {

        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = systemCacheManager.getCacheObject(verifyKey);
        systemCacheManager.deleteObject(verifyKey);

        if (isOpenQrcode) {
            if (captcha == null) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            if (!code.equalsIgnoreCase(captcha)) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }

        // 用户验证
        Authentication authentication;
        try {
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
            if (e instanceof BadCredentialsException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            } else {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new CustomException(e.getMessage());
            }
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /**
     * 无密码登录验证
     *
     * @param username 用户名
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public String login(String username, String code, String uuid) {
        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = systemCacheManager.getCacheObject(verifyKey);
        systemCacheManager.deleteObject(verifyKey);
        if (captcha == null) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha)) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
            throw new CaptchaException();
        }
        // 用户验证
        Authentication authentication = null;
        LoginUser loginUser;
        try {
            loginUser = (LoginUser) userDetailsService.loadUserByUsername(username);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
//            authentication = authenticationManager
//                    .authenticate(new UsernamePasswordAuthenticationToken(username,password));

        } catch (Exception e) {
            if (e instanceof BadCredentialsException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            } else {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new CustomException(e.getMessage());
            }
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
//        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /**
     * kerberosBackupLogin 登錄
     *
     * @param username
     * @param password
     * @return
     */
    public String kerberosBackupLogin(String username, String password, String code, String uuid, boolean isOpenQrcode) {

        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = systemCacheManager.getCacheObject(verifyKey);
        systemCacheManager.deleteObject(verifyKey);

        if (isOpenQrcode) {
            if (captcha == null) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            if (!code.equalsIgnoreCase(captcha)) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }

        LoginUser loginUser;
        try {

            // throw UsernameNotFoundException
            loginUser = (LoginUser) userDetailsService.loadUserByUsername(username);

            // throw Exception
            KerberosUtils.login(username, password, null);

            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
            return tokenService.createToken(loginUser);

        } catch (UsernameNotFoundException e) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
            throw new CustomException(e.getMessage());
        } catch (Exception e) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, "備用登錄失敗"));
            throw new CustomException("備用登錄失敗");
        }

    }

    /**
     * Kerberos 登錄
     *
     * @return
     */
    public String kerberosLogin() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        // 獲取當前 Windows 登錄的用戶名
        String username = AccessController.doPrivileged(new GetPropertyAction("user.name"));
        log.info("------AccessController.doPrivileged(new GetPropertyAction(\"user.name\")) : " + username);
        //String header = request.getHeader("Authorization");
        String header = String.valueOf(request.getSession().getAttribute("Authorization"));
        if (header != null && (header.startsWith("Negotiate ") || header.startsWith("Kerberos "))) {
            log.info("Received Negotiate Header for request " + request.getRequestURL() + ": " + header);
            byte[] base64Token = new byte[0];
            try {
                base64Token = header.substring(header.indexOf(" ") + 1).getBytes("UTF-8");
            } catch (UnsupportedEncodingException e) {
                log.error(ExceptionUtils.getStackTrace(e));
            }
            byte[] kerberosTicket = Base64.decode(base64Token);
            try {
                // throw Exception
                // ------------------sso 1------------------------
                if(this.keyTabLocation.startsWith("file:")) {
                    this.keyTabLocation = this.keyTabLocation.substring("file:".length());
                }
                if(this.keyTabLocation.startsWith("/") || this.keyTabLocation.startsWith("\\")) {
                    String pathname = request.getSession().getServletContext().getRealPath("/");
                    log.info("-----------------pathname " + pathname);
                    if(pathname.contains("webapps")) {
                        this.keyTabLocation =  pathname.substring(0, pathname.indexOf("webapps")) + this.keyTabLocation;
                        log.info("-----------------rebuild keyTabLocation " + this.keyTabLocation);
                    }
                }
                CustomerKerberosTicketValidator customerKerberosTicketValidator = new CustomerKerberosTicketValidator();
                customerKerberosTicketValidator.setServicePrincipal(this.servicePrincipal);
                customerKerberosTicketValidator.setKeyTabLocation("file:/" + this.keyTabLocation);
                customerKerberosTicketValidator.afterPropertiesSet();
                KerberosTicketValidation kerberosTicketValidation = customerKerberosTicketValidator.validateTicket(kerberosTicket);
                if (kerberosTicketValidation != null) {
                    log.info("------kerberosTicketValidation.username() : " + kerberosTicketValidation.username());
                }
                username = kerberosTicketValidation.username();
                // ------------------sso 2------------------------
//                username = cemeteryJaasKerberosTicketValidator.validateTicket(kerberosTicket);
//                Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, "admin123"));
//                log.info("------authentication.isAuthenticated() : " + authentication.isAuthenticated());

//                username = "admin";
                int index = username.indexOf("@");
                if (index > -1) {
                    username = username.substring(0, index);
                }
                request.getSession().setAttribute("isLogin","true");
//                request.getSession().removeAttribute("Authorization");
            } catch (Exception e) {
                log.error(ExceptionUtils.getStackTrace(e));
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, "一鍵登錄失敗"));
                throw new CustomException("一鍵登錄失敗");
            }
        } else {
            try {
                // throw Exception
                KerberosUtils.loginUseKeyTab(this.servicePrincipal, this.keyTabLocation, this.configDir);
            } catch (Exception e) {
                log.error(ExceptionUtils.getStackTrace(e));
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, "一鍵登錄失敗"));
                throw new CustomException("一鍵登錄失敗");
            }
        }
        LoginUser loginUser;
        // throw UsernameNotFoundException
        try {
            loginUser = (LoginUser) userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            log.error(ExceptionUtils.getStackTrace(e));
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
            throw new CustomException(e.getMessage());
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        return tokenService.createToken(loginUser);
    }
    /*
    商户登录
     */
    public Map<String, Object> merchantLogin(String username, String password, String code, String uuid, boolean isOpenQrcode) {
        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = systemCacheManager.getCacheObject(verifyKey);
        systemCacheManager.deleteObject(verifyKey);

        if (isOpenQrcode) {
          if (captcha == null) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
            throw new CaptchaExpireException();
          }
          if (!code.equalsIgnoreCase(captcha)) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
            throw new CaptchaException();
          }
        }

        // 用户验证
        Authentication authentication;
        try {
          // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
          authentication = authenticationManager
            .authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
          if (e instanceof BadCredentialsException) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
          } else {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
            throw new CustomException(e.getMessage());
          }
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        System.out.println("login success, get loginUser, to create token");
        return tokenService.createMerchantToken(loginUser);
    }
}
