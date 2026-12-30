package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.common.enums.DistributorPromotionApprovalStatusEnum;
import com.ruoyi.shop.common.enums.DistributorPromotionStatusEnum;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.mapper.ShopDistributorPromotionMapper;
import com.ruoyi.shop.model.DistributorPromotionModel;
import com.ruoyi.shop.service.IShopDistributorPromotionService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopPromoterService;
import com.ruoyi.shop.tools.NotifyMessageTools;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


/**
 * 【分销商促销】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-11-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopDistributorPromotionServiceImpl extends ServiceImpl<ShopDistributorPromotionMapper, ShopDistributorPromotion> implements IShopDistributorPromotionService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopDistributorPromotionMapper shopDistributorPromotionMapper;
    private final IShopDistributorService shopDistributorService;
    private final IShopPromoterService shopPromoterService;
    private final NotifyMessageTools messageTools;

    @Override
    public List<DistributorPromotionModel> getList(DistributorPromotionModel distributorPromotionModel) {
        return shopDistributorPromotionMapper.getList(distributorPromotionModel);
    }

    @Override
    public DistributorPromotionModel getDetail(Long id) {
        return shopDistributorPromotionMapper.getDetail(id);
    }

    @Override
    public ShopDistributorPromotion getValidByProductId(Long productId, Integer warehouseType) {
        Date now = new Date();
        return this.getOne(new LambdaQueryWrapper<ShopDistributorPromotion>()
                .eq(ShopDistributorPromotion::getProductId, productId)
                .eq(ShopDistributorPromotion::getWarehouseType, warehouseType)
                .eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode())
                .le(ShopDistributorPromotion::getBeginTime, now)
                .gt(ShopDistributorPromotion::getEndTime, now)
                .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.DEACTIVATED.getCode())
                .ne(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.OVER.getCode()));
    }

//    @Override
//    public boolean updateAndSendAppNotice(ShopDistributorPromotion distributorPromotion) {
//        return this.updateById(distributorPromotion);
//    }

    //    @Override
//    public boolean auditPromotion(ShopDistributorPromotion shopDistributorPromotion, Long approverID) {
//        ShopDistributorPromotion distributorPromotion = getById(shopDistributorPromotion.getId());
//        if (distributorPromotion == null) {
//            throw new RuntimeException("该促销记录不存在");
//        }
//        if (!distributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.NOT_APPROVED.getCode())) {
//            throw new RuntimeException("该分销商促销不处于待审批状态");
//        }
//        distributorPromotion.setApprove(approverID);
//        distributorPromotion.setApprovalStatus(shopDistributorPromotion.getApprovalStatus());
//        distributorPromotion.setApproveTime(new Date());
//        if (shopDistributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode())) {
//            distributorPromotion.setRejectReason(shopDistributorPromotion.getRejectReason());
//        }else{
//            List<ShopDistributorPromotion> distributorPromotionList = list(new LambdaQueryWrapper<ShopDistributorPromotion>()
//                    .eq(ShopDistributorPromotion::getProductId, distributorPromotion.getProductId())
//                    .eq(ShopDistributorPromotion::getSkuStockId, distributorPromotion.getSkuStockId())
//                    .eq(ShopDistributorPromotion::getStatus, DistributorPromotionStatusEnum.STARTED.getCode())
//                    .eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode()));
//            if (distributorPromotionList != null && distributorPromotionList.size() > 0) {
//                for (ShopDistributorPromotion promotion : distributorPromotionList) {
//                    promotion.setStatus(DistributorPromotionStatusEnum.DEACTIVATED.getCode());
//                }
//                updateBatchById(distributorPromotionList);
//            }
//
//        }
//        return updateAndSendAppNotice(distributorPromotion) ;
//    }
    @Override
    public boolean auditPromotion(Long promotionId, Long approverID, int approveStatus, String RejectResult, boolean isStartImmediately) {
        boolean result;
        try {
            ShopDistributorPromotion distributorPromotion = getById(promotionId);
            if (distributorPromotion == null) {
                throw new RuntimeException("该促销记录不存在");
            }
            if (!distributorPromotion.getApprovalStatus().equals(DistributorPromotionApprovalStatusEnum.NOT_APPROVED.getCode())) {
                throw new RuntimeException("该分销商促销不处于待审批状态");
            }
            Date datNow = new Date();
            distributorPromotion.setApprove(approverID);
            distributorPromotion.setApprovalStatus(approveStatus);
            distributorPromotion.setApproveTime(datNow);
            if (approveStatus == DistributorPromotionApprovalStatusEnum.AUDIT_REJECT.getCode()) {
                distributorPromotion.setRejectReason(RejectResult);
            } else {
                if (distributorPromotion.getEndTime().compareTo(new Date()) < 0) {
                    distributorPromotion.setStatus(DistributorPromotionStatusEnum.DEACTIVATED.getCode());
                } else {
                    LambdaQueryWrapper<ShopDistributorPromotion> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopDistributorPromotion::getProductId, distributorPromotion.getProductId());
                    lqw.eq(ShopDistributorPromotion::getWarehouseType, distributorPromotion.getWarehouseType());
                    lqw.in(ShopDistributorPromotion::getStatus, Arrays.asList(DistributorPromotionStatusEnum.STARTED.getCode(),
                            DistributorPromotionStatusEnum.NOT_STARTED.getCode()));
                    lqw.eq(ShopDistributorPromotion::getApprovalStatus, DistributorPromotionApprovalStatusEnum.APPROVED.getCode());
                    if (distributorPromotion.getSkuStockId() != null) {
                        logger.info("产品：" + distributorPromotion.getProductId() + "的Sku为:" + distributorPromotion.getSkuStockId());
                        lqw.eq(ShopDistributorPromotion::getSkuStockId, distributorPromotion.getSkuStockId());
                    } else {
                        logger.info("产品：" + distributorPromotion.getProductId() + "的Sku为Null");
                        lqw.isNull(ShopDistributorPromotion::getSkuStockId);
                    }

                    List<ShopDistributorPromotion> distributorPromotionList = list(lqw);
                    if (distributorPromotionList != null && distributorPromotionList.size() > 0) {
                        logger.info("产品：" + distributorPromotion.getProductId() + "的关联高佣促销单数量为" + distributorPromotionList.size());
                        for (ShopDistributorPromotion promotion : distributorPromotionList) {
                            promotion.setStatus(DistributorPromotionStatusEnum.DEACTIVATED.getCode());
                            logger.info("promotion ID：" + distributorPromotion.getId());
                        }
                       boolean Result= updateBatchById(distributorPromotionList);
                       logger.info("promotion update result：" + Result);
                    } else {
                        logger.info("产品：" + distributorPromotion.getProductId() + "的关联高佣促销单数量为0");
                    }
                    if (isStartImmediately) {
                        distributorPromotion.setBeginTime(datNow);
                        distributorPromotion.setStatus(DistributorPromotionStatusEnum.STARTED.getCode());
                        //发送远程通知
                        messageTools.sendHighCommissionMessage(distributorPromotion);
                    }
                }
            }

            result = updateById(distributorPromotion);
        } catch (Exception ex) {
            logger.error(ex.toString());
            throw ex;
        }
        return result;
    }

    @Override
    public DistributorPromotionModel getDetailByProductId(Long productId) {
        return baseMapper.getDetailByProductId(productId);
    }
}
