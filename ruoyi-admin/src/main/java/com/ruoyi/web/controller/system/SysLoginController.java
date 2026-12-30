package com.ruoyi.web.controller.system;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginBody;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysLoginService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysMenuService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import sun.security.action.GetPropertyAction;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.AccessController;
import java.util.List;
import java.util.Set;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
public class SysLoginController {

    private static final Logger log = LoggerFactory.getLogger(SysLoginController.class);

    @Value("${ruoyi.sso:false}")
    private String sso;


    private final SysLoginService loginService;

    private final ISysMenuService menuService;

    private final SysPermissionService permissionService;

    private final TokenService tokenService;

    private final ISysConfigService iSysConfigService;

    private final ISysConfigService sysConfigService;

//    @RequestMapping("/home")
//    public ModelAndView home() {
//        return new ModelAndView("home");
//    }
//
//    @RequestMapping("/hello")
//    public ModelAndView hello() {
//        return new ModelAndView("hello");
//    }
//
//    @RequestMapping("/login")
//    public ModelAndView login() {
//        return new ModelAndView("login");
//    }

//    @RequestMapping("/index")
//    public void index(HttpServletResponse response) throws IOException {
//        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
//        // 獲取當前 Windows 登錄的用戶名
//        String username = AccessController.doPrivileged(new GetPropertyAction("user.name"));
//        log.info("------AccessController.doPrivileged(new GetPropertyAction(\"user.name\")) : " + username);
//
//        String header = request.getHeader("Authorization");
//        if (header == null || (!header.startsWith("Negotiate ") && !header.startsWith("Kerberos "))) {
//            log.debug("Add header WWW-Authenticate:Negotiate to " + request.getRequestURL());
//            response.addHeader("WWW-Authenticate", "Negotiate");
//            response.setStatus(401);
//
//        }
//        String url = request.getRequestURL().toString();
//        response.sendRedirect(url + "index.html");
//    }

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody, HttpServletResponse response) {
      SysConfig sysConfig = sysConfigService.selectSysConfigByKey(SystemConfigConstant.IS_OPEN_LOGIN_QRCODE);
      // 取不到配置 默認開啟二維碼
      boolean isOpenQrcode;
      if (sysConfig == null) {
        isOpenQrcode = true;
      } else {
        isOpenQrcode = StringUtils.isBlank(sysConfig.getConfigValue()) || Boolean.parseBoolean(sysConfig.getConfigValue());
      }

        AjaxResult ajax = AjaxResult.success();
        boolean isOpenSso = Boolean.parseBoolean(sso); // 是否开启sso认证
        String token;
        if (isOpenSso) {
            // 是否備用登錄
            if (loginBody.getBackupLogin() != null && loginBody.getBackupLogin()) {
                token = loginService.kerberosBackupLogin(loginBody.getUsername(), loginBody.getPassword(),
                        loginBody.getCode(), loginBody.getUuid(), isOpenQrcode);
            } else {
                token = loginService.kerberosLogin();
            }
        } else {
            // 生成令牌
            token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                    loginBody.getUuid(), isOpenQrcode);
        }
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 登录方法 kerberosLogin
     *
     * @return 结果
     */
    @PostMapping("/getLoginWay")
    public AjaxResult getLoginWay() {
        AjaxResult ajax = AjaxResult.success();
        boolean isOpenSso = Boolean.parseBoolean(sso);
        if (isOpenSso) {
            ajax.put("loginWay", "kerberos");
        } else {
            ajax.put("loginWay", "normal");
        }
        return ajax;
    }

    /**
     * token過期時走的 登录方法 kerberosLogin
     *
     * @return 结果
     */
    @PostMapping("/kerberosLogin")
    public AjaxResult kerberosLogin() {
        AjaxResult ajax = AjaxResult.success();
        String token = this.loginService.kerberosLogin();
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 用户信息
        SysUser user = loginUser.getUser();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(user.getId());
        AjaxResult ajaxResult = AjaxResult.success(menuService.buildMenus(menus));
        return ajaxResult;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("setLanguage/{language}")
    public AjaxResult setLanguage(@PathVariable String language) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 設置用戶語言
        if(loginUser != null){
            loginUser.setLanguage(language);
            tokenService.setLoginUser(loginUser);
            return AjaxResult.success();
        }else{
            return AjaxResult.error();
        }
    }

}
