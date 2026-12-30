package com.ruoyi.web.controller.system;

import com.ruoyi.util.AesUtil;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.MerchantConfig;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.MerchantConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/system/merchantConfig")
@PropertySource(value = {"classpath:application-${spring.profiles.active}.yml"})
public class MerchantConfigController extends BaseController {
  @Autowired
  private MerchantConfigService merchantConfigService;
  @Autowired
  private TokenService tokenService;
  @Autowired
  private SysPermissionService permissionService;
  @Autowired
  private ISysUserService userService;
  @Value("${ruoyi.aes.key}")
  private String KEY;
  @Value("${ruoyi.merchantDBInitSql}")
  private String sqlPath;

  @PreAuthorize("@ss.hasPermi('system:merchantConfig:list')")
  @GetMapping("/list")
  public TableDataInfo list(MerchantConfig merchantConfig)
  {
    startPage();
    List<MerchantConfig> list = merchantConfigService.selectMerchantConfigList(merchantConfig);
    return getDataTable(list);
  }

  /**
   * 根据商户配置编号获取详细信息
   */
  @PreAuthorize("@ss.hasPermi('system:merchantConfig:query')")
  @GetMapping(value = "/{id}")
  public AjaxResult getInfo(@PathVariable Long id) {
    MerchantConfig merchantConfig = merchantConfigService.selectMerchantConfigById(id);
    return AjaxResult.success(merchantConfig);
  }

  /**
   * 新增商户配置
   */
  @PreAuthorize("@ss.hasPermi('system:merchantConfig:add')")
  @PostMapping
  public AjaxResult add(@Validated @RequestBody MerchantConfig merchantConfig) {
    if (UserConstants.NOT_UNIQUE.equals(merchantConfigService.checkDomainName(merchantConfig))) {
      return AjaxResult.error("新增商户配置'" + merchantConfig.getName() + "'失败，商户配置名称已存在");
    }
    try {
      if (StringUtils.isNotEmpty(merchantConfig.getDbPwd())) {
        merchantConfig.setDbPwd(AesUtil.aesEncryptStr(merchantConfig.getDbPwd(), KEY));
      }
      if (StringUtils.isNotEmpty(merchantConfig.getRedisPwd())) {
        merchantConfig.setRedisPwd(AesUtil.aesEncryptStr(merchantConfig.getRedisPwd(), KEY));
      }
    } catch (Exception ex) {
      return AjaxResult.error("密码加密失败");
    }
    merchantConfig.setCreateDbStatus("0");
    merchantConfig.setCreateTime(new Date());
    merchantConfig.setUpdateBy(SecurityUtils.getUsername());
    return toAjax(merchantConfigService.insertMerchantConfig(merchantConfig));

  }

  /**
   * 修改保存商户配置
   */
  @PreAuthorize("@ss.hasPermi('system:merchantConfig:edit')")
  @PutMapping
  public AjaxResult edit(@Validated @RequestBody MerchantConfig merchantConfig)
  {
    if (UserConstants.NOT_UNIQUE.equals(merchantConfigService.checkDomainName(merchantConfig))) {
      return AjaxResult.error("修改商户配置'" + merchantConfig.getDomainName() + "'失败，商户Domain名称已存在");
    }
    if (UserConstants.NOT_UNIQUE.equals(merchantConfigService.checkDbName(merchantConfig))) {
      return AjaxResult.error("修改商户配置'" + merchantConfig.getDbName() + "'失败，数据库名称已存在");
    }
    if (StringUtils.isNotEmpty(merchantConfig.getDbPwd())) {
      try {
        merchantConfig.setDbPwd(AesUtil.aesEncryptStr(merchantConfig.getDbPwd(), KEY));
      } catch (Exception ex) {
        return AjaxResult.error("db_pwd加密失败");
      }
    }
    if (StringUtils.isNotEmpty(merchantConfig.getRedisPwd())) {
      try {
        merchantConfig.setRedisPwd(AesUtil.aesEncryptStr(merchantConfig.getRedisPwd(), KEY));
      } catch (Exception ex) {
        return AjaxResult.error("redis_pwd加密失败");
      }
    }
    merchantConfig.setUpdateBy(SecurityUtils.getUsername());
    if (merchantConfigService.updateMerchantConfig(merchantConfig) > 0)
    {
      // 更新缓存用户权限
      LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
      if (StringUtils.isNotNull(loginUser.getUser()) && !loginUser.getUser().isAdmin())
      {
        loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
        loginUser.setUser(userService.selectUserByUserName(loginUser.getUser().getUserName()));
        tokenService.setLoginUser(loginUser);
      }
      return AjaxResult.success();
    }
    return AjaxResult.error("修改商户配置'" + merchantConfig.getName() + "'失败，请联系管理员");
  }

  /**
   * 批量刪除
   */
  @PreAuthorize("@ss.hasPermi('system:merchantConfig:remove')")
  @DeleteMapping("/{ids}")
  public AjaxResult remove(@PathVariable Long[] ids)
  {
    return toAjax(merchantConfigService.deleteMerchantConfigs(ids));
  }

  @PreAuthorize("@ss.hasPermi('system:merchantConfig:sql')")
  @PostMapping("/sqlGenerate")
  public AjaxResult sqlGenerate(@RequestBody MerchantConfig merchantConfig) {
    try {
      // 设置状态为"处理中"
      merchantConfig.setCreateDbStatus("1");
      merchantConfigService.updateMerchantConfigStatus(merchantConfig);

      // 密码解密
      try {
        String dbPwd = merchantConfig.getDbPwd();
        if (StringUtils.isNotEmpty(dbPwd)) {
          dbPwd = AesUtil.aesDecodeStr(dbPwd, KEY);
        }
        merchantConfig.setDbPwd(dbPwd);
        String redisPwd = merchantConfig.getRedisPwd();
        if (StringUtils.isNotEmpty(redisPwd)) {
          redisPwd = AesUtil.aesDecodeStr(redisPwd, KEY);
        }
        merchantConfig.setRedisPwd(redisPwd);
      } catch (Exception ex) {
        merchantConfig.setCreateDbStatus("3");
        merchantConfigService.updateMerchantConfigStatus(merchantConfig);
        return AjaxResult.error("密码解密失败: " + ex.getMessage());
      }

      // 创建数据库
      merchantConfigService.createDataBase(merchantConfig);

      // 异步执行SQL脚本（在独立线程中执行，异常会在异步方法内部处理）
      merchantConfigService.runSqlFromAbsolutePath(merchantConfig);

      logger.info("商户 {} 的数据库创建任务已提交，正在后台执行", merchantConfig.getDbName());
      return AjaxResult.success("数据库" + merchantConfig.getDbName() + "已开始创建，请稍后查看状态");

    } catch (Exception err) {
      // 这里的catch只能捕获同步执行的异常（如createDataBase失败）
      logger.error("数据库创建失败: {}", err.getMessage(), err);
      merchantConfig.setCreateDbStatus("3");
      merchantConfigService.updateMerchantConfigStatus(merchantConfig);
      return AjaxResult.error(err.getMessage());
    }
  }

  /**
   * 检查domainName是否合法
   *
   * @return 结果
   */
  @GetMapping("/checkDomainName/{domainName}")
  public AjaxResult checkDomainName(@PathVariable String domainName) {
    MerchantConfig merchantConfig  = merchantConfigService.selectMerchantConfigByDomainName(domainName);
    if (StringUtils.isNotNull(merchantConfig)) {
      return AjaxResult.success(merchantConfig);
    } else {
      return AjaxResult.error("域名不合法，请联系管理员");
    }
  }
}
