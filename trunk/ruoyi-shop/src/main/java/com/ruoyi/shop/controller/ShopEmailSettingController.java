package com.ruoyi.shop.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.shop.model.EmailSettingModel;
import com.ruoyi.shop.service.IShopOrderSettingService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/emailSetting")
public class ShopEmailSettingController extends BaseController {

    private final ISysConfigService sysConfigService;

    private final IShopOrderSettingService iShopOrderSettingService;

    /**
     * 查询对应的参数设置
     *
     * @return
     */
    @PreAuthorize("@ss.hasPermi('shop:emailSetting:list')")
    @GetMapping("/list")
    public AjaxResult list() {

        EmailSettingModel emailSettingModel = new EmailSettingModel();

        emailSettingModel.setDomesticBankEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_BANK_REMITTANCE_EMAIL));
        emailSettingModel.setOverseasBankEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_BANK_REMITTANCE_EMAIL));
        emailSettingModel.setDistributorEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DISTRIBUTOR_APPLICATION_EMAIL));
        emailSettingModel.setRefundEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_RETURN_APPLICATION));
        emailSettingModel.setDistributorWithdrawEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DISTRIBUTOR_WITHDRAW_EMAIL));
        emailSettingModel.setPaymentCompletedDeliveryNoticeEmail(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.PAYMENT_COMPLETED_DELIVERY_NOTICE_EMAIL));


        return AjaxResult.success(emailSettingModel);

    }

    /**
     * 修改配置设置
     *
     * @param emailSettingModel
     * @return
     */

    @PreAuthorize("@ss.hasPermi('shop:emailSetting:edit')")
    @Log(title = "订单设置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmailSettingModel emailSettingModel) {
        logger.info("----------------对应的值------------" + emailSettingModel);
        return toAjax(iShopOrderSettingService.updateEmailSetting(emailSettingModel) ? 1 : 0);
    }
}
