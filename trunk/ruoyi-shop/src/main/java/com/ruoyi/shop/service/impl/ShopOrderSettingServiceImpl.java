package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopOrderSetting;
import com.ruoyi.shop.mapper.ShopOrderSettingMapper;
import com.ruoyi.shop.model.EmailSettingModel;
import com.ruoyi.shop.model.OrderSettingModel;
import com.ruoyi.shop.service.IShopOrderSettingService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 订单设置Service业务层处理
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopOrderSettingServiceImpl extends ServiceImpl<ShopOrderSettingMapper, ShopOrderSetting> implements IShopOrderSettingService {
    private final ISysConfigService sysConfigService;

    @Override
    public List<ShopOrderSetting> getAdList() {
        return baseMapper.getAdList();
    }


    @Transactional
    @Override
    public boolean updateByPrimaryKeySelective(OrderSettingModel orderSettingModel) {
        try {
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.SECKILL.getCode() + "'", orderSettingModel.getSeckill());
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.COMPLETE.getCode() + "'", orderSettingModel.getComplete());
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.DELIVERY.getCode() + "'", orderSettingModel.getDelivery());
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.REFUNDPERIOD.getCode() + "'", orderSettingModel.getRefundPeriod());
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.NORMAL.getCode() + "'", orderSettingModel.getNormal());
            baseMapper.updateByPrimaryKeySelective("'" + OrderSettingEnums.SHOPPING.getCode() + "'", orderSettingModel.getShopping());

            SysConfig sysConfig;
            if (StringUtils.isNotBlank(orderSettingModel.getDomesticAuthOrderAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DOMESTIC_AUTH_ORDER_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getDomesticAuthOrderAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getOverseasAuthOrderAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.OVERSEAS_AUTH_ORDER_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getOverseasAuthOrderAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getBankTransferLimitAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.BANK_TRANSFER_LIMIT_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getBankTransferLimitAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getBondedMaxAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.BONDED_MAX_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getBondedMaxAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getDomesticMaxAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DOMESTIC_MAX_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getDomesticMaxAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getOverseasMaxAmount())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.OVERSEAS_MAX_AMOUNT);
                sysConfig.setConfigValue(orderSettingModel.getOverseasMaxAmount());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getBankOrderMaxTime())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.BANK_ORDER_MAX_TIME);
                sysConfig.setConfigValue(orderSettingModel.getBankOrderMaxTime());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getSelfQrcodeMaxTime())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME);
                sysConfig.setConfigValue(orderSettingModel.getSelfQrcodeMaxTime());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getDistributorProfitMax())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DISTRIBUTOR_PROFIT_MAX);
                sysConfig.setConfigValue(orderSettingModel.getDistributorProfitMax());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getRefundMaxBack())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.REFUND_MAX_BACK);
                sysConfig.setConfigValue(orderSettingModel.getRefundMaxBack());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getSelfOrderTake())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.SELF_ORDER_TAKE);
                sysConfig.setConfigValue(orderSettingModel.getSelfOrderTake());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getSelfOrderOut())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.SELF_ORDER_OUT);
                sysConfig.setConfigValue(orderSettingModel.getSelfOrderOut());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getSelfOrderInvalid())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.SELF_ORDER_invalid);
                sysConfig.setConfigValue(orderSettingModel.getSelfOrderInvalid());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getOverseasComplete())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(OrderSettingEnums.OVERSEAS_COMPLETE.getCode());
                sysConfig.setConfigValue(orderSettingModel.getOverseasComplete());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(orderSettingModel.getSecondDistributorProfitPercent())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(OrderSettingEnums.SECOND_DISTRIBUTOR_PROFIT_PERCENT.getCode());
                sysConfig.setConfigValue(orderSettingModel.getSecondDistributorProfitPercent());
                this.sysConfigService.updateConfig(sysConfig);
            }

            if (StringUtils.isNotBlank(orderSettingModel.getDistributorDefaultProfitPercent())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(OrderSettingEnums.DISTRIBUTOR_PROFIT_DEFAULT.getCode());
                sysConfig.setConfigValue(orderSettingModel.getDistributorDefaultProfitPercent());
                this.sysConfigService.updateConfig(sysConfig);
            }

            return true;
        } catch (Exception e) {
            System.out.println("-------------发生错误的原因--------------" + e.getMessage());
            return false;
        }

    }

    @Override
    public boolean updateEmailSetting(EmailSettingModel emailSettingModel) {
        try {
            SysConfig sysConfig;
            if (StringUtils.isNotBlank(emailSettingModel.getDomesticBankEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DOMESTIC_BANK_REMITTANCE_EMAIL);
                sysConfig.setConfigValue(emailSettingModel.getDomesticBankEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(emailSettingModel.getOverseasBankEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.OVERSEAS_BANK_REMITTANCE_EMAIL);
                sysConfig.setConfigValue(emailSettingModel.getOverseasBankEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(emailSettingModel.getDistributorEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DISTRIBUTOR_APPLICATION_EMAIL);
                sysConfig.setConfigValue(emailSettingModel.getDistributorEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(emailSettingModel.getRefundEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_RETURN_APPLICATION);
                sysConfig.setConfigValue(emailSettingModel.getRefundEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(emailSettingModel.getDistributorWithdrawEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.DISTRIBUTOR_WITHDRAW_EMAIL);
                sysConfig.setConfigValue(emailSettingModel.getDistributorWithdrawEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            if (StringUtils.isNotBlank(emailSettingModel.getPaymentCompletedDeliveryNoticeEmail())) {
                sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.PAYMENT_COMPLETED_DELIVERY_NOTICE_EMAIL);
                sysConfig.setConfigValue(emailSettingModel.getPaymentCompletedDeliveryNoticeEmail());
                this.sysConfigService.updateConfig(sysConfig);
            }
            return true;
        } catch (Exception e) {
            System.out.println("-------------发生错误的原因--------------" + e.getMessage());
            return false;
        }
    }
}
