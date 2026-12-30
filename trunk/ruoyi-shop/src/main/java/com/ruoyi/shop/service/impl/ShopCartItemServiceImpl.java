package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.ExceptionUtil;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.mapper.ShopCartItemMapper;
import com.ruoyi.shop.model.ShopCartItemModel;
import com.ruoyi.shop.model.ShopLogPriceModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.ProductTools;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 购物车Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@Service
public class ShopCartItemServiceImpl extends ServiceImpl<ShopCartItemMapper, ShopCartItem> implements IShopCartItemService {
    private static final Logger logger = LoggerFactory.getLogger(ShopCartItemServiceImpl.class);
    @Autowired
    private IShopSkuStockService shopSkuStockService;
    @Autowired
    private IShopProductService shopProductService;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopBondedWarehouseService shopBondedWarehouseService;
    @Autowired
    private IShopDomesticWarehouseService shopDomesticWarehouseService;
    @Autowired
    private IShopOverseasWarehouseService shopOverseasWarehouseService;
    @Autowired
    private IShopActivitySkuService shopActivitySkuService;
    @Autowired
    private IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
    @Autowired
    private IErpInventoryService erpInventoryService;
    @Autowired
    private ProductTools productTools;


    @Override
    public List<ShopCartItem> getCartListByMemberId(Long memberId) {
        LambdaQueryWrapper<ShopCartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartItem::getMemberId, memberId);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopCartItemModel> getCartModelListByMemberId(Long memberId, Integer warehouseType) {
        List<ShopCartItemModel> result;
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            result = baseMapper.getCartBondedListByMemberId(memberId);
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            result = baseMapper.getCartDomesticListByMemberId(memberId);
        } else {
            result = baseMapper.getCartOverseasListByMemberId(memberId);
        }
        return result;
    }

    @Override
    public ShopCartItem getShopCartItemBuyNow(Long skuId, Long productId, Integer warehouseType, Long memberId, Long quantity, Integer activityType, Long activityId, Integer franchiseeType) throws Exception {
        ShopCartItem shopCartItem = new ShopCartItem();
        ShopProduct shopProduct = shopProductService.getById(productId);
        ShopMember shopMember = shopMemberService.getById(memberId);
        ShopActivitySku shopActivitySku;
        ShopSeckillActivityTimeSku shopSeckillActivityTimeSku;
        //判断是否为活动商品
        shopCartItem.setActivityType(activityType);
        if (activityId != null) {
            //如果该商品为活动商品则skuId为活动SKU表的ID
            if (ActivityType.ACTIVITY.getCode().equals(activityType)) {
                shopCartItem.setActivityProductId(activityId);
                if (skuId != null) {
                    shopActivitySku = shopActivitySkuService.getById(skuId);
                    skuId = shopActivitySku.getSkuStockId();
                } else {
                    shopActivitySku = shopActivitySkuService.getByAcProductId(activityId, skuId, null);
                }
                shopCartItem.setPrice(shopActivitySku.getPrice());
            }
            if (ActivityType.SECKILL.getCode().equals(activityType)) {
                shopCartItem.setSeckillProductId(activityId);
                if (skuId != null) {
                    shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(skuId);
                    skuId = shopSeckillActivityTimeSku.getSkuStockId();
                } else {
                    shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(activityId, skuId, null);
                }
                shopCartItem.setPrice(shopSeckillActivityTimeSku.getPrice());
            }
        }
        if (SpecTypeEnum.NOTNULL.getCode().equals(shopProduct.getSpecType())) {
            ShopSkuStock shopSkuStock = shopSkuStockService.getById(skuId);
            shopCartItem.setProductSkuId(shopSkuStock.getId());
            shopCartItem.setProductWarehouseId(shopSkuStock.getProductWarehouseId());
            this.setShopPrice(activityType, shopCartItem, shopSkuStock, franchiseeType);
            shopCartItem.setMemberPrice(shopSkuStock.getPrice());
            shopCartItem.setProductAttr(shopSkuStock.getSpData());
            if (StringUtils.isNotEmpty(shopSkuStock.getPic())) {
                shopCartItem.setProductPic(shopSkuStock.getPic());
            } else {
                shopCartItem.setProductPic(shopProduct.getPic());
            }
            shopCartItem.setProductSkuCode(shopSkuStock.getSkuCode());

        } else {
            shopCartItem.setProductPic(shopProduct.getPic());
            if (ProductType.SINGPRODUCT.getCode().equals(shopProduct.getProductType())) {
                if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
                    ShopBondedWarehouse bondedWarehouse = shopBondedWarehouseService.getOneByProductId(shopProduct.getId());
                    shopCartItem.setProductWarehouseId(bondedWarehouse.getId());
                    this.setShopPrice(activityType, shopCartItem, bondedWarehouse, franchiseeType);
                    shopCartItem.setMemberPrice(bondedWarehouse.getPrice());
                } else if (WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouseType)) {
                    ShopOverseasWarehouse overseasWarehouse = shopOverseasWarehouseService.getOneByProductId(shopProduct.getId());
                    shopCartItem.setProductWarehouseId(overseasWarehouse.getId());
                    this.setShopPrice(activityType, shopCartItem, overseasWarehouse, franchiseeType);
                    shopCartItem.setMemberPrice(overseasWarehouse.getPrice());
                } else {
                    ShopDomesticWarehouse domesticWarehouse = shopDomesticWarehouseService.getOneByProductId(shopProduct.getId());
                    shopCartItem.setProductWarehouseId(domesticWarehouse.getId());
                    this.setShopPrice(activityType, shopCartItem, domesticWarehouse, franchiseeType);
                    shopCartItem.setMemberPrice(domesticWarehouse.getPrice());
                }
            } else {
                this.setShopPrice(activityType, shopCartItem, shopProduct, franchiseeType);
                shopCartItem.setMemberPrice(shopProduct.getPrice());
            }
        }
        shopCartItem.setCreateDate(new Date());
        shopCartItem.setModifyDate(new Date());
        shopCartItem.setDeleteStatus(DeleteStatus.N.getCode());
        if (shopMember != null) {
            shopCartItem.setMemberId(shopMember.getId());
            shopCartItem.setMemberNickname(shopMember.getNickname());
        }
        shopCartItem.setProductBrand(shopProduct.getBrandName());
        shopCartItem.setProductCategoryId(shopProduct.getProductCategoryId());
        shopCartItem.setProductId(shopProduct.getId());
        shopCartItem.setProductName(shopProduct.getName());
        shopCartItem.setProductSn(shopProduct.getProductSn());
        shopCartItem.setProductSubTitle(shopProduct.getSubTitle());
        shopCartItem.setQuantity(quantity);
        shopCartItem.setWarehouseType(warehouseType);
        shopCartItem.setProductType(shopProduct.getProductType());
        return shopCartItem;
    }

    public void setShopPrice(Integer activityType, ShopCartItem shopCartItem, Object obj, Integer franchiseeType) throws Exception {
        if (ActivityType.COMMON.getCode().equals(activityType)) {
            shopCartItem.setPrice(productTools.setShopPrice(obj, franchiseeType));
        }
    }

    @Override
    public boolean saveCartItemBySkuId(Long skuId, Long productId, Integer warehouseType, Long memberId, Long quantity, Integer activityType, Long activityId, Integer franchiseeType) throws Exception {
        return this.save(this.getShopCartItemBuyNow(skuId, productId, warehouseType, memberId, quantity, activityType, activityId, franchiseeType));
    }

    @Override
    public boolean updateQuantityById(Long id, Long quantity) {
        return baseMapper.updateQuantityById(id, quantity) > 0;
    }

    @Override
    public ShopCartItem getOneByMemberId(Long productId, Long skuId, Integer warehouseType, Long memberId, Integer activityType, Long activityId) {
        LambdaQueryWrapper<ShopCartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartItem::getProductId, productId);
        queryWrapper.eq(ShopCartItem::getMemberId, memberId);
        queryWrapper.eq(ShopCartItem::getWarehouseType, warehouseType);
        queryWrapper.eq(ShopCartItem::getActivityType, activityType);
        //当该商品是活动的话skuID就是活动sku表的id
        if (ActivityType.ACTIVITY.getCode().equals(activityType)) {
            queryWrapper.eq(ShopCartItem::getActivityProductId, activityId);
            skuId = shopActivitySkuService.getByAcProductId(activityId, skuId, null).getSkuStockId();
        } else if (ActivityType.SECKILL.getCode().equals(activityType)) {
            queryWrapper.eq(ShopCartItem::getSeckillProductId, activityId);
            skuId = shopSeckillActivityTimeSkuService.getByAcProductId(activityId, skuId, null).getSkuStockId();
        }
        if (skuId != null) {
            queryWrapper.eq(ShopCartItem::getProductSkuId, skuId);
        }
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopCartItem> getListByIds(String ids) {
        List<ShopCartItem> shopCartItemList = new ArrayList<>();
        String[] idss = ids.split(",");
        for (String id : idss) {
            if (StringUtils.isNotEmpty(id)) {
                shopCartItemList.add(this.getById(Long.parseLong(id)));
            }
        }
        return shopCartItemList;
    }

    @Override
    public Long getInventoryByCartItemId(Long id) {
        ShopCartItem shopCartItem = this.getById(id);
        if (ActivityType.ACTIVITY.getCode().equals(shopCartItem.getActivityType())) {
            ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(shopCartItem.getActivityProductId(), null, shopCartItem.getProductSkuId());
            return shopActivitySku.getSurplusStock().longValue();
        } else if (ActivityType.SECKILL.getCode().equals(shopCartItem.getActivityType())) {
            ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(shopCartItem.getSeckillProductId(), null, shopCartItem.getProductSkuId());
            return shopSeckillActivityTimeSku.getSurplusStock().longValue();
        } else {
            return erpInventoryService.getSaleStockByProductIdAndWarehouseType(shopCartItem.getProductId(), shopCartItem.getWarehouseType());
        }
    }

    @Override
    public boolean checkInventory(Long id, Long num) {
        Long stock = this.getInventoryByCartItemId(id);
        return num <= stock;
    }

    @Override
    public String getActivityStatus(Long cartItemAcId, Integer type) {
        return baseMapper.getActivityStatus(cartItemAcId, type);
    }

    @Override
    public void updateCartItemPrice(ShopLogPriceModel shopLogPriceModel) {
        this.logPrice(shopLogPriceModel);
//        LambdaQueryWrapper<ShopCartItem> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(ShopCartItem::getActivityType,activityType);
//        if(ActivityType.ACTIVITY.getCode().equals(activityType)){
//            queryWrapper.eq(ShopCartItem::getActivityProductId,activityId);
//        }else if(ActivityType.SECKILL.getCode().equals(activityType)){
//            queryWrapper.eq(ShopCartItem::getSeckillProductId,activityId);
//        }
//        if(productId != null){
//            queryWrapper.eq(ShopCartItem::getProductId,productId);
//        }
//        if(skuId != null){
//            queryWrapper.eq(ShopCartItem::getProductSkuId,skuId);
//        }
//        if(warehouseType != null){
//            queryWrapper.eq(ShopCartItem::getWarehouseType,warehouseType);
//        }
        List<ShopCartItem> shopCartItemList = baseMapper.getListByFranchiseeType(shopLogPriceModel.getActivityType(), shopLogPriceModel.getProductId(), shopLogPriceModel.getSkuId(), shopLogPriceModel.getActivityId(), shopLogPriceModel.getWarehouseType(), shopLogPriceModel.getFranchiseeType());
        for (ShopCartItem shopCartItem : shopCartItemList) {
            if (shopLogPriceModel.getPrice().compareTo(shopCartItem.getPrice()) != 0) {
                shopCartItem.setPrice(shopLogPriceModel.getPrice());
                if (shopLogPriceModel.getActivityId() == null) {
                    shopCartItem.setMemberPrice(shopLogPriceModel.getMemberPrice());
                }
                this.updateById(shopCartItem);
            }
        }
    }

    public void logPrice(ShopLogPriceModel shopLogPriceModel) {
        try {
            logger.info("用户名：：：" + shopLogPriceModel.getUserName());
            logger.info("用户名ID：：：" + shopLogPriceModel.getUserId());
            if (ActivityType.COMMON.getCode().equals(shopLogPriceModel.getActivityType())) {
                ShopProduct shopProduct = shopProductService.getById(shopLogPriceModel.getProductId());
                logger.info("productId：：：" + shopProduct.getId());
                logger.info("商品名称：：：" + shopProduct.getName());
            } else {
                logger.info("activityType：：：" + shopLogPriceModel.getActivityType());
                logger.info("activityProductId：：：" + shopLogPriceModel.getActivityId());
            }
            logger.info("skuId：：：" + shopLogPriceModel.getSkuId());
            logger.info("warehouseType：：：" + shopLogPriceModel.getWarehouseType());
            logger.info("franchiseeType：：：" + shopLogPriceModel.getFranchiseeType());
            FranchiseeTypeEnum franchiseeTypeEnum = FranchiseeTypeEnum.convert(shopLogPriceModel.getFranchiseeType());
            logger.info("加盟价类型：：：" + (franchiseeTypeEnum == null ? "会员价" : franchiseeTypeEnum.getName()));
            logger.info("商品价格oldPrice：：：" + shopLogPriceModel.getOldPrice());
            logger.info("商品价格newPrice：：：" + shopLogPriceModel.getPrice());

        } catch (Exception e) {
            logger.error(ExceptionUtil.getExceptionMessage(e));
        }
    }

    @Override
    public Long getInventoryByArea(String province, ShopCartItem shopCartItem) {
        if (ActivityType.COMMON.getCode().equals(shopCartItem.getActivityType())) {
            Long stock = erpInventoryService.getInventoryByArea(province, shopCartItem.getProductId(), shopCartItem.getProductSkuId(), shopCartItem.getWarehouseType());
            if (stock <= 0L) {
                return 0L;
            } else {
                return stock;
            }
        } else if (ActivityType.SECKILL.getCode().equals(shopCartItem.getActivityType())) {
            long acStock = shopSeckillActivityTimeSkuService.getByAcProductId(shopCartItem.getSeckillProductId(), null, shopCartItem.getProductSkuId()).getSurplusStock().longValue();
            return Math.max(acStock, 0L);
        } else {
            long acStock = shopActivitySkuService.getByAcProductId(shopCartItem.getActivityProductId(), null, shopCartItem.getProductSkuId()).getSurplusStock().longValue();
            return Math.max(acStock, 0L);
        }
    }

    @Override
    public void updateCartItemByShopDistributor(Long memberID, Integer type) {
        LambdaQueryWrapper<ShopCartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartItem::getMemberId, memberID);
        queryWrapper.eq(ShopCartItem::getActivityType, ActivityType.COMMON.getCode());
        List<ShopCartItem> shopCartItemList = this.list(queryWrapper);
        ShopSkuStock shopSkuStock;
        ShopSuperWarehouse shopSuperWarehouse;
        ShopProduct shopProduct;
        for (ShopCartItem shopCartItem : shopCartItemList) {
            //单品
            if (ProductType.SINGPRODUCT.getCode().equals(shopCartItem.getProductType())) {
                //多规格
                if (shopCartItem.getProductSkuId() != null) {
                    shopSkuStock = shopSkuStockService.getById(shopCartItem.getProductSkuId());
                    if (DistributorLevelTypeEnums.SECOND_LEVEL.getCode().equals(type)) {
                        shopCartItem.setPrice(shopSkuStock.getSecAgentPrice());
                    } else if (DistributorLevelTypeEnums.FIRST_LEVEL.getCode().equals(type)) {
                        shopCartItem.setPrice(shopSkuStock.getAgentPrice());
                    } else {
                        shopCartItem.setPrice(shopSkuStock.getPrice());
                    }
                } else {
                    //无规格
                    shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopCartItem.getProductId(), shopCartItem.getWarehouseType());
                    if (DistributorLevelTypeEnums.SECOND_LEVEL.getCode().equals(type)) {
                        shopCartItem.setPrice(shopSuperWarehouse.getSecAgentPrice());
                    } else if (DistributorLevelTypeEnums.FIRST_LEVEL.getCode().equals(type)) {
                        shopCartItem.setPrice(shopSuperWarehouse.getAgentPrice());
                    } else {
                        shopCartItem.setPrice(shopSuperWarehouse.getPrice());
                    }
                }
            } else {
                //套装
                shopProduct = shopProductService.getById(shopCartItem.getProductId());
                if (DistributorLevelTypeEnums.SECOND_LEVEL.getCode().equals(type)) {
                    shopCartItem.setPrice(shopProduct.getSecAgentPrice());
                } else if (DistributorLevelTypeEnums.FIRST_LEVEL.getCode().equals(type)) {
                    shopCartItem.setPrice(shopProduct.getAgentPrice());
                } else {
                    shopCartItem.setPrice(shopProduct.getPrice());
                }
            }
            this.updateById(shopCartItem);
        }
    }
}
