package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.shop.common.enums.DistributorPromotionApprovalStatusEnum;
import com.ruoyi.shop.common.enums.DistributorPromotionStatusEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.service.IShopDistributorPromotionService;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.thread.SendAppNoticeThread;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 分销商促销定时开始和结束
 */
@Component("DistributorPromotionChangeStatusTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DistributorPromotionChangeStatusTask {
    private final IShopDistributorPromotionService shopDistributorPromotionService;

    private final NotifyMessageTools messageTools;


    public void distributorPromotionChangeStatus() {
        List<ShopDistributorPromotion> shopDistributorPromotionList = shopDistributorPromotionService.list(new LambdaQueryWrapper<ShopDistributorPromotion>()
                .in(ShopDistributorPromotion :: getStatus, Arrays.asList(DistributorPromotionStatusEnum.NOT_STARTED.getCode()
                        ,DistributorPromotionStatusEnum.STARTED.getCode()))
                .eq(ShopDistributorPromotion :: getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode()));
        if (shopDistributorPromotionList != null && shopDistributorPromotionList.size() > 0) {
            for (ShopDistributorPromotion distributorPromotion : shopDistributorPromotionList) {
                Date now = new Date();
                ShopDistributorPromotion shopDistributorPromotion=shopDistributorPromotionService.getById(distributorPromotion.getId());
                if (shopDistributorPromotion.getStatus().equals(DistributorPromotionStatusEnum.NOT_STARTED.getCode())) {
                    if (shopDistributorPromotion.getBeginTime().compareTo(now) <= 0 && now.before(shopDistributorPromotion.getEndTime())) {
                        shopDistributorPromotion.setStatus(DistributorPromotionStatusEnum.STARTED.getCode());
                        shopDistributorPromotionService.updateById(shopDistributorPromotion);
                        //发送远程通知
                        messageTools.sendHighCommissionMessage(shopDistributorPromotion);
                    } else if (now.after(shopDistributorPromotion.getEndTime())) {
                        shopDistributorPromotion.setStatus(DistributorPromotionStatusEnum.OVER.getCode());
                        shopDistributorPromotionService.updateById(shopDistributorPromotion);
                    }
                }else {
                    if (now.after(shopDistributorPromotion.getEndTime())) {
                        shopDistributorPromotion.setStatus(DistributorPromotionStatusEnum.OVER.getCode());
                        shopDistributorPromotionService.updateById(shopDistributorPromotion);

                    }
                }
            }
        }
    }
}
