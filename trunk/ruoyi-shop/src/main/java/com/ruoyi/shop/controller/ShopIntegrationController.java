package com.ruoyi.shop.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.common.enums.IntegrationConfigType;
import com.ruoyi.shop.common.enums.IntegrationSourceType;
import com.ruoyi.shop.common.exception.IntegrationException;
import com.ruoyi.shop.domain.ShopIntegrationChangeHistory;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;
import com.ruoyi.shop.model.ShopIntegrationConfigModel;
import com.ruoyi.shop.model.ShopIntegrationHistoryExportModel;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分规则管理Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/integration")
public class ShopIntegrationController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ISysConfigService sysConfigService;

    private final IShopIntegrationChangeHistoryService integrationChangeHistoryService;

    private final TokenService tokenService;

    /**
     * 积分历史 list
     */
    @PreAuthorize("@ss.hasPermi('shop:integration:history')")
    @GetMapping("/history")
    public TableDataInfo integrationHistory(ShopIntegrationChangeHistoryModel params) {
        startPage();
        List<ShopIntegrationChangeHistoryModel> historyList = this.integrationChangeHistoryService.getIntegrationChangeHistoryList(params);
        CommonUtils.historyListFinallySetting(historyList);
        return getDataTable(historyList);
    }

    /**
     * 回显积分 config 相关字段
     */
    @PreAuthorize("@ss.hasPermi('shop:integration:config')")
    @GetMapping("/config")
    public AjaxResult integrationConfig(ShopIntegrationConfigModel params) {
        ShopIntegrationConfigModel integrationModel = new ShopIntegrationConfigModel();
        if (params.getType().intValue() == IntegrationConfigType.OBTAIN.getCode()) {
            integrationModel.setLoginEveryDay(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.LOGIN_EVERY_DAY));
            integrationModel.setProductComment(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.PRODUCT_COMMENT));
            integrationModel.setMemberRegister(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MEMBER_REGISTER));
            integrationModel.setOrderChangeIntegration(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_CHANGE_INTEGRATION));
        } else {
            integrationModel.setDeductionPerAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DEDUCTION_PER_AMOUNT));
            integrationModel.setMaxPercentPerOrder(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAX_PERCENT_PER_ORDER));
            integrationModel.setUseUnit(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.USE_UNIT));
            integrationModel.setCouponStatus(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.COUPON_STATUS));
        }
        return AjaxResult.success(integrationModel);
    }

    /**
     * 修改积分规则
     */
    @PreAuthorize("@ss.hasPermi('shop:integration:config')")
    @Log(title = "修改积分规则", businessType = BusinessType.UPDATE)
    @PutMapping("/config/{type}")
    public AjaxResult integrationConfigUpdate(@PathVariable("type") Long type, @RequestBody ShopIntegrationConfigModel integrationModel) {
        SysConfig sysConfig;
        try {
            if (type.intValue() == IntegrationConfigType.OBTAIN.getCode()) {

                if (StringUtils.isNotBlank(integrationModel.getLoginEveryDay())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.LOGIN_EVERY_DAY);
                    sysConfig.setConfigValue(integrationModel.getLoginEveryDay());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getProductComment())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.PRODUCT_COMMENT);
                    sysConfig.setConfigValue(integrationModel.getProductComment());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getMemberRegister())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.MEMBER_REGISTER);
                    sysConfig.setConfigValue(integrationModel.getMemberRegister());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getOrderChangeIntegration())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.ORDER_CHANGE_INTEGRATION);
                    sysConfig.setConfigValue(integrationModel.getOrderChangeIntegration());
                    this.sysConfigService.updateConfig(sysConfig);
                }

            } else {

                if (StringUtils.isNotBlank(integrationModel.getDeductionPerAmount())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DEDUCTION_PER_AMOUNT);
                    sysConfig.setConfigValue(integrationModel.getDeductionPerAmount());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getMaxPercentPerOrder())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.MAX_PERCENT_PER_ORDER);
                    sysConfig.setConfigValue(integrationModel.getMaxPercentPerOrder());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getUseUnit())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.USE_UNIT);
                    sysConfig.setConfigValue(integrationModel.getUseUnit());
                    this.sysConfigService.updateConfig(sysConfig);
                }

                if (StringUtils.isNotBlank(integrationModel.getCouponStatus())) {
                    sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.COUPON_STATUS);
                    sysConfig.setConfigValue(integrationModel.getCouponStatus());
                    this.sysConfigService.updateConfig(sysConfig);
                }

            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return toAjax(0);
        }
        return toAjax(1);
    }

    /**
     * 修改积分
     */
    @PreAuthorize("@ss.hasPermi('shop:integration:change')")
    @Log(title = "修改积分", businessType = BusinessType.UPDATE)
    @PutMapping("/change")
    public AjaxResult changeIntegration(@RequestBody ShopIntegrationChangeHistory params, HttpServletRequest request) {
        try {
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null) {
                params.setOperateMan(loginUser.getUser().getUserName());
            }
            this.integrationChangeHistoryService.changeIntegration(params, IntegrationSourceType.ADMINISTRATOR_CHANGE.getCode());
        } catch (IntegrationException e) {
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success();
    }

    /**
     * 导出商城会员列表
     */
    @PreAuthorize("@ss.hasPermi('shop:member:export')")
    @Log(title = "商城会员", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ShopIntegrationChangeHistoryModel params) {
        List<ShopIntegrationChangeHistoryModel> historyList = this.integrationChangeHistoryService.getIntegrationChangeHistoryList(params);
        CommonUtils.historyListFinallySetting(historyList);
        List<ShopIntegrationHistoryExportModel> shopIntegrationHistoryExportModelList = new ArrayList<>();
        for (ShopIntegrationChangeHistoryModel shopIntegrationChangeHistoryModel : historyList) {
            ShopIntegrationHistoryExportModel shopIntegrationHistoryExportModel = new ShopIntegrationHistoryExportModel();
            shopIntegrationHistoryExportModel.setMemberUsername(shopIntegrationChangeHistoryModel.getMemberUsername());
            if (StringUtils.isNotNull(shopIntegrationChangeHistoryModel.getBeforeIntegration())) {
                shopIntegrationHistoryExportModel.setBeforeIntegration(String.valueOf(shopIntegrationChangeHistoryModel.getBeforeIntegration()));
            } else {
                shopIntegrationHistoryExportModel.setBeforeIntegration("");
            }
            if (shopIntegrationChangeHistoryModel.getChangeType() == 0) {
                shopIntegrationHistoryExportModel.setSaveChangeCount("+" + shopIntegrationChangeHistoryModel.getChangeCount());
                if (StringUtils.isNotNull(shopIntegrationChangeHistoryModel.getBeforeIntegration())) {
                    shopIntegrationHistoryExportModel.setAfterIntegration(String.valueOf(shopIntegrationChangeHistoryModel.getBeforeIntegration() + shopIntegrationChangeHistoryModel.getChangeCount()));
                }
            } else {
                shopIntegrationHistoryExportModel.setExpenditureChangeCount("-" + shopIntegrationChangeHistoryModel.getChangeCount());
                if (StringUtils.isNotNull(shopIntegrationChangeHistoryModel.getBeforeIntegration())) {
                    shopIntegrationHistoryExportModel.setAfterIntegration(String.valueOf(shopIntegrationChangeHistoryModel.getBeforeIntegration() - shopIntegrationChangeHistoryModel.getChangeCount()));
                }
            }
            shopIntegrationHistoryExportModel.setSourceType(shopIntegrationChangeHistoryModel.getSourceType());
            shopIntegrationHistoryExportModel.setOperateMan(shopIntegrationChangeHistoryModel.getOperateMan());
            shopIntegrationHistoryExportModel.setCreateTime(shopIntegrationChangeHistoryModel.getCreateTime());
            if (StringUtils.isNotEmpty(shopIntegrationChangeHistoryModel.getOperateNote())) {
                shopIntegrationHistoryExportModel.setOperateNote(shopIntegrationChangeHistoryModel.getChangeDescription() + "（" + shopIntegrationChangeHistoryModel.getOperateNote() + "）");
            } else {
                shopIntegrationHistoryExportModel.setOperateNote(shopIntegrationChangeHistoryModel.getChangeDescription());
            }
            shopIntegrationHistoryExportModelList.add(shopIntegrationHistoryExportModel);
        }
        ExcelUtil<ShopIntegrationHistoryExportModel> util = new ExcelUtil<>(ShopIntegrationHistoryExportModel.class);
        return util.exportExcel(shopIntegrationHistoryExportModelList, "IntegrationHistory");
    }

}



