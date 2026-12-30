package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.model.ShopCartItemModel;
import com.ruoyi.shop.model.ShopLogPriceModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车Service接口
 *
 * @author ruoyi
 * @date 2021-03-16
 */
public interface IShopCartItemService extends IService<ShopCartItem> {

    List<ShopCartItem> getCartListByMemberId(Long memberId);

    /**
     * 通过会员ID与仓库类型获取购物车商品
     * @param memberId 会员id
     * @param warehouseType 仓库类型
     * @return
     */
    List<ShopCartItemModel> getCartModelListByMemberId(Long memberId,Integer warehouseType);

    /**
     * 构建购物车实体类
     * @param skuId
     * @param productId
     * @param warehouseType
     * @param memberId
     * @param quantity
     * @param activityType
     * @param activityId
     * @return
     */
    ShopCartItem getShopCartItemBuyNow(Long skuId,Long productId,Integer warehouseType,Long memberId,Long quantity,Integer activityType,Long activityId,Integer distributorLevelType) throws Exception;

    @Transactional
    boolean saveCartItemBySkuId(Long skuId,Long productId,Integer warehouseType,Long memberId,Long quantity,Integer activityType,Long activityId,Integer franchiseeType) throws Exception;

    @Transactional
    boolean updateQuantityById(Long id,Long quantity);

    ShopCartItem getOneByMemberId(Long productId,Long skuId,Integer warehouseType,Long memberId,Integer activityType,Long activityId);

    List<ShopCartItem> getListByIds(String ids);

    Long getInventoryByCartItemId(Long id);

    boolean checkInventory(Long id,Long num);

    String getActivityStatus(Long cartItemAcId,Integer type);

    void updateCartItemPrice(ShopLogPriceModel shopLogPriceModel);

    Long getInventoryByArea(String province,ShopCartItem shopCartItem);

    /**
     * type：1 - 一级分销商, 2 - 二级分销商
     */
    void updateCartItemByShopDistributor(Long memberID, Integer type);

}
