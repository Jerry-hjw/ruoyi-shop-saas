package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.common.enums.RefundStatusEnum;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component("ReturnGoodsTimeOutTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ReturnGoodsTimeOutTask {
    private static Logger logger = LoggerFactory.getLogger(ReturnGoodsTimeOutTask.class);

    @Qualifier("shopOrderRefundApplyService")
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final ISysConfigService sysConfigService;

    public void returnGoodsTimeOut() {

        logger.info("====================returnGoodsTimeOut begin==========================");

        List<ShopOrderReturnApply> orderReturnApplyList = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                .eq(ShopOrderReturnApply :: getStatus, RefundStatusEnum.REVIEW_PASS.getCode()));
        try {
            int day = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.REFUND_MAX_BACK));
            for (ShopOrderReturnApply orderReturnApply : orderReturnApplyList) {
                if (orderReturnApply.getHandleTime().compareTo(DateUtils.addDays(new Date(), -day)) < 0) {
                    orderReturnApply.setStatus(RefundStatusEnum.REVIEW_REJECT.getCode());
                    shopOrderReturnApplyService.updateById(orderReturnApply);
                }
            }
        }catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        logger.info("====================returnGoodsTimeOut begin==========================");
    }
}
