package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.SeckillActivityStatusEnums;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.RfidStatusLogOperateTypeEnum;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.ActivityStatusEnum;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.mapper.ShopProductDetailMapper;
import com.ruoyi.shop.mapper.ShopSecondkillActivityMapper;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import com.ruoyi.shop.service.*;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * seckillActivityService业务层处理
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@Service
public class ShopSecondkillActivityServiceImpl extends ServiceImpl<ShopSecondkillActivityMapper, ShopSecondkillActivity> implements IShopSecondkillActivityService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;

    @Autowired
    private IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;

    @Autowired
    private IShopSeckillSkuWarehouseProductsService shopSeckillSkuWarehouseProductsService;

    @Autowired
    private IShopSecondkillActivityTimeService shopSecondkillActivityTimeService;

    @Autowired
    private RfidStatusLogTools rfidStatusLogTools;

    @Autowired
    private IShopSeckillActivityTimeProductService shopSeckillActivityTimeProductService;

    @Autowired
    private IShopSeckillTimeSkuWarehouseService shopSeckillTimeSkuWarehouseService;
    @Autowired
    private InventoryHandler inventoryHandler;
    @Autowired
    private SubInventoryHandler subInventoryHandler;
    @Autowired
    private ShopProductDetailMapper shopProductDetailMapper;




    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public boolean activityAudit(ShopSecondkillActivity shopActivity) {
        boolean b;
        try {
            Map<String, SubInventorModel> oSubWarehouses;
            this.updateById(shopActivity);
            if (shopActivity.getAuditStatus() == ActivityAuditStatusEnums.approved.getCode().intValue()) {

                List<ShopActivityHistoryModel> shopActivityHistoryModels = shopSecondkillActivityTimeService.getShopActivityHistoryModel(shopActivity.getId());
                shopActivityHistoryModels.removeAll(Collections.singleton(null));
                int intQty;
                for (ShopActivityHistoryModel oItem : shopActivityHistoryModels) {
                    intQty = oItem.getCount();
                    inventoryHandler.updateInventoryAndCreateHistory(oItem.getWarehouseId(), oItem.getProductId(), oItem.getSkuStockId(),
                            SourceTypeEnums.seckillActivityApproved.getCode(), shopActivity.getId(), "",
                            0L, oItem.getProductType(), -intQty, intQty, 0);
                    //处理rfid表相关
                    oSubWarehouses = this.LockRefidRelated(oItem);

                    if (oSubWarehouses != null) {
                        SubInventorModel subInventorModel;
                        for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                            subInventorModel = oitem.getValue();
                            subInventoryHandler.updateSubInventoryAndCreateHistory(
                                    subInventorModel.getWarehouseId(),
                                    subInventorModel.getWarehouseSubId(),
                                    subInventorModel.getProductId(),
                                    subInventorModel.getSkuStockId(),
                                    SourceTypeEnums.seckillActivityApproved.getCode(),
                                    shopActivity.getId(),
                                    "",
                                    subInventorModel.getUnitId(),
                                    subInventorModel.getProductType(),
                                    -subInventorModel.getQty().intValue(),
                                    subInventorModel.getQty().intValue(),
                                    0);

                        }
                    }
                }

            }
            b = true;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException();
        }
        return b;

    }

    public Map<String, SubInventorModel> LockRefidRelated(ShopActivityHistoryModel model) {
        Map<String, SubInventorModel> map = new HashMap<>();
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getById(model.getActivitySkuId());
            List<ErpWarehouseProducts> erpWarehouseProductsList;
            ErpWarehouseProducts erpWarehouseProducts;
            Date now = new Date();
            ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts;
            SubInventorModel subInventorModel;
            String SubWarehouseKey;
            erpWarehouseProductsList = erpWarehouseProductsService.getByProductInfoStatus(model.getWarehouseId(), model.getProductId(), shopSeckillActivityTimeSku.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode());
            for (int i = 0; i < shopSeckillActivityTimeSku.getCount(); i++) {
                erpWarehouseProducts = erpWarehouseProductsList.get(i);
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动审核通过(原)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), shopSeckillActivityTimeSku.getId().toString());
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.SECKILL.getCode());
                erpWarehouseProducts.setUpdateTime(now);
                erpWarehouseProductsService.updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动审核通过(新)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), shopSeckillActivityTimeSku.getId().toString(), logId);
                shopSeckillSkuWarehouseProducts = new ShopSeckillSkuWarehouseProducts();
                shopSeckillSkuWarehouseProducts.setSeckillTimeProductId(shopSeckillActivityTimeSku.getSeckillTimeProductId());
                shopSeckillSkuWarehouseProducts.setSeckillActivityTimeSkuId(shopSeckillActivityTimeSku.getId());
                shopSeckillSkuWarehouseProducts.setWarehouseProductsId(erpWarehouseProducts.getId());
                shopSeckillSkuWarehouseProducts.setStatus(ActivityStatusEnum.TO_BE_SALES.getCode());
                shopSeckillSkuWarehouseProductsService.save(shopSeckillSkuWarehouseProducts);
                SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
                subInventorModel = map.get(SubWarehouseKey);
                if (subInventorModel == null) {
                    subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                            erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                    map.put(SubWarehouseKey, subInventorModel);
                } else {
                    subInventorModel.setQty(subInventorModel.getQty() + 1);
                }
            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return map;

    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public boolean activityOffShelf(ShopSecondkillActivity shopActivity) {
        boolean b;
        try {
            Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
            Integer LockQty;
            this.updateById(shopActivity);
            //更新对应时间状态
            shopSecondkillActivityTimeService.updateStatusByAcId(shopActivity.getStatus(), shopActivity.getId());
            List<ShopActivityHistoryModel> shopActivityHistoryModels = shopSecondkillActivityTimeService.getShopActivityHistoryModel(shopActivity.getId());
            shopActivityHistoryModels.removeAll(Collections.singleton(null));
            for (ShopActivityHistoryModel oItem : shopActivityHistoryModels) {
                LockQty = oItem.getSurplusStock();
                if (LockQty > 0) {
                    inventoryHandler.updateInventoryAndCreateHistory(oItem.getWarehouseId(), oItem.getProductId(), oItem.getSkuStockId(),
                            SourceTypeEnums.seckillActivityOffShelf.getCode(), shopActivity.getId(), "",
                            0L, oItem.getProductType(), LockQty, -LockQty, 0);
                }
                //更新rfid表
                this.ReleaseRfidProduct(oItem.getActivitySkuId(), oSubWarehouses);
            }
            SubInventorModel subInventorModel;
            for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                subInventorModel = oitem.getValue();
                subInventoryHandler.updateSubInventoryAndCreateHistory(
                        subInventorModel.getWarehouseId(),
                        subInventorModel.getWarehouseSubId(),
                        subInventorModel.getProductId(),
                        subInventorModel.getSkuStockId(),
                        SourceTypeEnums.seckillActivityOffShelf.getCode(),
                        shopActivity.getId(),
                        "",
                        subInventorModel.getUnitId(),
                        subInventorModel.getProductType(),
                        subInventorModel.getQty().intValue(),
                        -subInventorModel.getQty().intValue(),
                        0);

            }
            b = true;
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        }
        return b;
    }

    public void ReleaseRfidProduct(Long activitySkuId, Map<String, SubInventorModel> map) {
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            ErpWarehouseProducts erpWarehouseProducts;
            Date now = new Date();
            String SubWarehouseKey;
            SubInventorModel subInventorModel;
            //获取所有帮顶该活动规格商品的rfid商品
            List<ShopSeckillSkuWarehouseProducts> shopActivitySkuWarehouseProductsList = shopSeckillSkuWarehouseProductsService.getListByActivityId(activitySkuId);
            for (ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts : shopActivitySkuWarehouseProductsList) {
                //判断rfid表是否已生成订单，生成订单则不处理，未生成则将状态改为待销售并且类型改为普通商品
                if (shopSeckillSkuWarehouseProducts.getStatus() == ActivityStatusEnum.TO_BE_SALES.getCode().intValue()) {
                    shopSeckillSkuWarehouseProducts.setStatus(ActivityStatusEnum.SOLD_OUT.getCode());
                    shopSeckillSkuWarehouseProductsService.updateById(shopSeckillSkuWarehouseProducts);
                    erpWarehouseProducts = erpWarehouseProductsService.getById(shopSeckillSkuWarehouseProducts.getWarehouseProductsId());
                    if ((erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.SECKILL.getCode().intValue() ||
                            erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.ACTIVITY.getCode().intValue()) &&
                            erpWarehouseProducts.getStatus() == WarehouseProductsStatusEnum.LOCKED.getCode().intValue()) {

                        Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(原)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString());
                        erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
                        erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                        erpWarehouseProducts.setUpdateTime(now);
                        erpWarehouseProductsService.updateById(erpWarehouseProducts);
                        this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(新)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString(), logId);
                        SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
                        subInventorModel = map.get(SubWarehouseKey);
                        if (subInventorModel == null) {
                            subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                                    erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                            map.put(SubWarehouseKey, subInventorModel);
                        } else {
                            subInventorModel.setQty(subInventorModel.getQty() + 1);
                        }
                    } else {
                        throw new RuntimeException("编号为：" + erpWarehouseProducts.getProductId() + " 的活动商品状态异常");
                    }

                }

            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
    }

    @Override
    public boolean getCheckActivityTime(ShopSecondkillActivity shopSecondkillActivity) {
        LambdaQueryWrapper<ShopSecondkillActivity> queryWrapper = new LambdaQueryWrapper<>();
        if (shopSecondkillActivity.getId() != null) {
            queryWrapper.notIn(ShopSecondkillActivity::getId, shopSecondkillActivity.getId());
        }
        queryWrapper.in(ShopSecondkillActivity::getStatus, Arrays.asList(ShopActivityStatusEnums.NOT_START.getCode(),
                ShopActivityStatusEnums.NOT_START.getCode(), ShopActivityStatusEnums.STOP.getCode(), ShopActivityStatusEnums.IN_PROGRESS.getCode()));
        queryWrapper.in(ShopSecondkillActivity::getAuditStatus, Arrays.asList(ActivityAuditStatusEnums.toBeReviewed.getCode(),
                ActivityAuditStatusEnums.approved.getCode()));
        List<ShopSecondkillActivity> shopSecondkillActivityList = this.list(queryWrapper);
        for (ShopSecondkillActivity shopSecondkillActivity1 : shopSecondkillActivityList) {
            if (shopSecondkillActivity.getEndDate().compareTo(shopSecondkillActivity1.getEndDate()) == 0) {
                return false;
            } else if (shopSecondkillActivity.getEndDate().compareTo(shopSecondkillActivity1.getEndDate()) < 0) {
                if (shopSecondkillActivity.getEndDate().compareTo(shopSecondkillActivity1.getBeginDate()) > 0) {
                    return false;
                }
            } else {
                if (shopSecondkillActivity.getBeginDate().compareTo(shopSecondkillActivity1.getEndDate()) < 0) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ShopSecondkillActivity getBySkuId(Long skuId) {
        return baseMapper.getBySkuId(skuId);
    }

    @Override
    public ShopSecondkillActivity getByAcProductId(Long acProductId) {
        return baseMapper.getByAcProductId(acProductId);
    }

    @Override
    public void copySpikeActivity(ShopSecondkillActivity secondkillActivity) {
        ShopSecondkillActivity activity = super.getOne(new LambdaQueryWrapper<ShopSecondkillActivity>()
                .ne(ShopSecondkillActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode())
                .ne(ShopSecondkillActivity::getAuditStatus, ActivityAuditStatusEnums.failPassAudit.getCode())
                .orderByDesc(ShopSecondkillActivity::getEndDate).last("limit 1"));
        Date lastDate = new Date();
        if (activity != null) {
            lastDate = activity.getEndDate();
        }
        Date newDate = (DateUtils.ceiling(lastDate, Calendar.DATE));

        //创建新秒杀活动
        ShopSecondkillActivity shopSecondkillActivity = new ShopSecondkillActivity();
        shopSecondkillActivity.setTitle(secondkillActivity.getTitle());
        shopSecondkillActivity.setBeginDate(newDate);
        shopSecondkillActivity.setEndDate(DateUtils.ceiling(newDate, Calendar.DATE));
        shopSecondkillActivity.setLogo(secondkillActivity.getLogo());
        shopSecondkillActivity.setBigPic(secondkillActivity.getBigPic());
        shopSecondkillActivity.setStatus(SeckillActivityStatusEnums.NOT_START.getCode());
        shopSecondkillActivity.setSort(0L);
        shopSecondkillActivity.setCreateTime(new Date());
        shopSecondkillActivity.setAuditStatus(ActivityAuditStatusEnums.toBeReviewed.getCode());
        super.save(shopSecondkillActivity);

        List<ShopSecondkillActivityTime> secondkillActivityTimeList = shopSecondkillActivityTimeService.list(new LambdaQueryWrapper<ShopSecondkillActivityTime>()
                .eq(ShopSecondkillActivityTime::getActivityId, secondkillActivity.getId()));

        //复制秒杀活动时间段
        if (secondkillActivityTimeList != null && secondkillActivityTimeList.size() > 0) {
            for (ShopSecondkillActivityTime secondkillActivityTime : secondkillActivityTimeList) {
                ShopSecondkillActivityTime shopSecondkillActivityTime = new ShopSecondkillActivityTime();
                shopSecondkillActivityTime.setName(secondkillActivityTime.getName());
                shopSecondkillActivityTime.setActivityId(shopSecondkillActivity.getId());
                shopSecondkillActivityTime.setBeginTime(secondkillActivityTime.getBeginTime());
                shopSecondkillActivityTime.setEndTime(secondkillActivityTime.getEndTime());
                shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.NOT_START.getCode());
                shopSecondkillActivityTime.setCreateTime(new Date());
                shopSecondkillActivityTimeService.save(shopSecondkillActivityTime);

                List<ShopSeckillActivityTimeProduct> shopSeckillActivityTimeProducts = shopSeckillActivityTimeProductService.list(new LambdaQueryWrapper<ShopSeckillActivityTimeProduct>()
                        .eq(ShopSeckillActivityTimeProduct::getSeckillTimeId, secondkillActivityTime.getId()));

                //复制秒杀时间段的商品
                if (shopSeckillActivityTimeProducts != null && shopSeckillActivityTimeProducts.size() > 0) {
                    for (ShopSeckillActivityTimeProduct seckillActivityTimeProduct : shopSeckillActivityTimeProducts) {
                        ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct = new ShopSeckillActivityTimeProduct();
                        shopSeckillActivityTimeProduct.setProductId(seckillActivityTimeProduct.getProductId());
                        shopSeckillActivityTimeProduct.setSeckillTimeId(shopSecondkillActivityTime.getId());
                        shopSeckillActivityTimeProduct.setCreateTime(new Date());
                        shopSeckillActivityTimeProduct.setSort(seckillActivityTimeProduct.getSort());
                        shopSeckillActivityTimeProduct.setWarehouseType(seckillActivityTimeProduct.getWarehouseType());
                        shopSeckillActivityTimeProduct.setShelfStatus(ProductPublishStatus.ON_SALE.getCode());
                        shopSeckillActivityTimeProductService.save(shopSeckillActivityTimeProduct);

                        List<ShopSeckillActivityTimeSku> shopSeckillActivityTimeSkus = shopSeckillActivityTimeSkuService.list(new LambdaQueryWrapper<ShopSeckillActivityTimeSku>()
                                .eq(ShopSeckillActivityTimeSku::getSeckillTimeProductId, seckillActivityTimeProduct.getId()));

                        //复制商品规格详细信息
                        if (shopSeckillActivityTimeSkus != null && shopSeckillActivityTimeSkus.size() > 0) {
                            for (ShopSeckillActivityTimeSku shopSeckillActivityTimeSku : shopSeckillActivityTimeSkus) {
                                ShopSeckillActivityTimeSku seckillActivityTimeSku = new ShopSeckillActivityTimeSku();
                                seckillActivityTimeSku.setSeckillTimeProductId(shopSeckillActivityTimeProduct.getId());
                                seckillActivityTimeSku.setSkuStockId(shopSeckillActivityTimeSku.getSkuStockId());
                                seckillActivityTimeSku.setCount(0);
                                seckillActivityTimeSku.setSurplusStock(0);
                                seckillActivityTimeSku.setLimitCount(shopSeckillActivityTimeSku.getLimitCount());
                                seckillActivityTimeSku.setSort(shopSeckillActivityTimeSku.getSort());
                                seckillActivityTimeSku.setCreateTime(new Date());
                                seckillActivityTimeSku.setPrice(shopSeckillActivityTimeSku.getPrice());
                                shopSeckillActivityTimeSkuService.save(seckillActivityTimeSku);

                                if (seckillActivityTimeProduct.getShowPriceSkuId().equals(shopSeckillActivityTimeSku.getId())) {
                                    shopSeckillActivityTimeProduct.setShowPriceSkuId(seckillActivityTimeSku.getId());
                                    shopSeckillActivityTimeProductService.updateById(shopSeckillActivityTimeProduct);
                                }

                                List<ShopSeckillTimeSkuWarehouse> shopSeckillTimeSkuWarehouses = shopSeckillTimeSkuWarehouseService.list(new LambdaQueryWrapper<ShopSeckillTimeSkuWarehouse>()
                                        .eq(ShopSeckillTimeSkuWarehouse::getSeckillTimeSkuId, shopSeckillActivityTimeSku.getId()));

                                //复制分配把库存关联信息
                                if (shopSeckillTimeSkuWarehouses != null && shopSeckillTimeSkuWarehouses.size() > 0) {
                                    for (ShopSeckillTimeSkuWarehouse shopSeckillTimeSkuWarehouse : shopSeckillTimeSkuWarehouses) {
                                        ShopSeckillTimeSkuWarehouse seckillTimeSkuWarehouse = new ShopSeckillTimeSkuWarehouse();
                                        seckillTimeSkuWarehouse.setSeckillTimeSkuId(seckillActivityTimeSku.getId());
                                        seckillTimeSkuWarehouse.setWarehouseId(shopSeckillTimeSkuWarehouse.getWarehouseId());
                                        seckillTimeSkuWarehouse.setCount(0);
                                        seckillTimeSkuWarehouse.setCreateTime(new Date());
                                        shopSeckillTimeSkuWarehouseService.save(seckillTimeSkuWarehouse);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 检查秒杀活动是否存在下架商品
     * @param secondkillActivityId 秒杀活动id
     * @return
     */
    @Override
    public Boolean checkProductPublishStatus(Long secondkillActivityId) {
        ArrayList<Integer> codeList = new ArrayList<>();
        List<ShopSecondkillActivityTime> list = shopSecondkillActivityTimeService.lambdaQuery()
                .eq(ShopSecondkillActivityTime::getActivityId, secondkillActivityId)
                .list();
        for (ShopSecondkillActivityTime shopSecondkillActivityTime : list) {
            List<ShopSeckillActivityTimeProduct> shopSeckillActivityTimeProducts = shopSeckillActivityTimeProductService.lambdaQuery()
                    .eq(ShopSeckillActivityTimeProduct::getSeckillTimeId, shopSecondkillActivityTime.getId()).list();
            for (ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct : shopSeckillActivityTimeProducts) {
                ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.lambdaQuery()
                        .eq(ShopSeckillActivityTimeSku::getId, shopSeckillActivityTimeProduct.getShowPriceSkuId())
                        .one();
                Integer statusCode = shopProductDetailMapper.getProductPublishStatus(
                        shopSeckillActivityTimeProduct.getProductId(),
                        shopSeckillActivityTimeSku.getSkuStockId(),
                        shopSeckillActivityTimeProduct.getWarehouseType());
                codeList.add(statusCode);
            }
        }
        return codeList.contains(ProductPublishStatus.OFF_SALE.getCode());
    }
}
