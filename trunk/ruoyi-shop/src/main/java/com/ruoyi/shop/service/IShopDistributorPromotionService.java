package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import com.ruoyi.shop.model.DistributorPromotionModel;

import java.util.List;

/**
 * 【分销商促销】Service接口
 *
 * @author ruoyi
 * @date 2021-11-17
 */
public interface IShopDistributorPromotionService extends IService<ShopDistributorPromotion> {

    List<DistributorPromotionModel> getList(DistributorPromotionModel distributorPromotionModel);

    DistributorPromotionModel getDetail(Long id);

     ShopDistributorPromotion getValidByProductId(Long productId,Integer warehouseType) ;
//     boolean updateAndSendAppNotice(ShopDistributorPromotion distributorPromotion);

    boolean auditPromotion(Long promotionId, Long approverID, int approveStatus, String RejectResult,boolean isStartImmediately);

    DistributorPromotionModel getDetailByProductId(Long productId);
}
