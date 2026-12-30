package com.ruoyi.shop.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.shop.model.OrderSettingModel;
import com.ruoyi.shop.service.IShopOrderSettingService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 订单设置Controller
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderSetting")
public class ShopOrderSettingController extends BaseController {

    private final IShopOrderSettingService iShopOrderSettingService;

    private final ISysConfigService sysConfigService;

    /**
     * 查询对应的参数设置
     *
     * @return
     */
    @PreAuthorize("@ss.hasPermi('shop:orderSetting:list')")
    @GetMapping("/list")
    public AjaxResult list() {

        OrderSettingModel orderSettingModel = new OrderSettingModel();

        orderSettingModel.setSeckill(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SECKILL.getCode()));
        orderSettingModel.setComplete(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode()));
        orderSettingModel.setOverseasComplete(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.OVERSEAS_COMPLETE.getCode()));
        orderSettingModel.setDelivery(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.DELIVERY.getCode()));
        orderSettingModel.setRefundPeriod(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.REFUNDPERIOD.getCode()));
        orderSettingModel.setNormal(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.NORMAL.getCode()));
        orderSettingModel.setShopping(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SHOPPING.getCode()));

        orderSettingModel.setDomesticAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_AUTH_ORDER_AMOUNT));
        orderSettingModel.setOverseasAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_AUTH_ORDER_AMOUNT));
        orderSettingModel.setBankTransferLimitAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.BANK_TRANSFER_LIMIT_AMOUNT));

        orderSettingModel.setBondedMaxAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.BONDED_MAX_AMOUNT));
        orderSettingModel.setDomesticMaxAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_MAX_AMOUNT));
        orderSettingModel.setOverseasMaxAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_MAX_AMOUNT));
        orderSettingModel.setBankOrderMaxTime(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.BANK_ORDER_MAX_TIME));
        orderSettingModel.setSelfQrcodeMaxTime(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
        orderSettingModel.setDistributorProfitMax(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DISTRIBUTOR_PROFIT_MAX));
        orderSettingModel.setRefundMaxBack(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.REFUND_MAX_BACK));
        orderSettingModel.setSelfOrderTake(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_TAKE));
        orderSettingModel.setSelfOrderOut(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_OUT));
        orderSettingModel.setSelfOrderInvalid(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_invalid));

        orderSettingModel.setSecondDistributorProfitPercent(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SECOND_DISTRIBUTOR_PROFIT_PERCENT.getCode()));

        orderSettingModel.setDistributorDefaultProfitPercent(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.DISTRIBUTOR_PROFIT_DEFAULT.getCode()));
        return AjaxResult.success(orderSettingModel);

    }

    /**
     * 修改配置设置
     *
     * @param orderSettingModel
     * @return
     */

    @PreAuthorize("@ss.hasPermi('shop:orderSetting:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody OrderSettingModel orderSettingModel) {
        logger.info("----------------对应的值------------" + orderSettingModel);
        return toAjax(iShopOrderSettingService.updateByPrimaryKeySelective(orderSettingModel) ? 1 : 0);
    }

}
