package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.mapper.ErpB2bOrderDetailRfidMapper;
import com.ruoyi.erp.service.IErpB2bOrderDetailRfidService;
import com.ruoyi.model.domain.ErpConstituteProductRfid;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpWarehouseProductsForm;
import com.ruoyi.erp.form.ErpWarehouseProductsQueryForm;
import com.ruoyi.erp.mapper.ErpConstituteProductRfidMapper;
import com.ruoyi.erp.mapper.ErpWarehouseProductsMapper;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.model.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-02
 */
@Service
public class ErpWarehouseProductsServiceImpl extends ServiceImpl<ErpWarehouseProductsMapper, ErpWarehouseProducts>implements IErpWarehouseProductsService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String WAREHOUSE_PRODUCTS_LOCK_KEY = "warehouseProductsLockKey";
    @Autowired
    private ErpConstituteProductRfidMapper erpConstituteProductRfidMapper;
    @Autowired
    private IErpWarehouseSubService erpWarehouseSubService;
    @Autowired
    private  RfidStatusLogTools rfidStatusLogTools;
    @Autowired
    private  IErpInventoryService erpInventoryService;
    @Autowired
    private ErpB2bOrderDetailRfidMapper erpB2bOrderDetailRfidMapper;


    @Override
    public List<ErpWarehouseProductsModel> getModelListByForm(ErpWarehouseProductsForm queryForm) {
        return this.baseMapper.selectModelListByForm(queryForm);
    }

    @Override
    public List<ErpWarehouseProducts> getListByForm(ErpWarehouseProductsForm queryForm) {
        LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

        if (queryForm.getWarehouseSubId() != null) {
            lqw.eq(ErpWarehouseProducts::getWarehouseSubId, queryForm.getWarehouseSubId());
        }

        if (queryForm.getWarehouseProductType() != null) {
            lqw.eq(ErpWarehouseProducts::getWarehouseProductType, queryForm.getWarehouseProductType());
        }
//
//		if (queryForm.getIsAssembled() != null) {
//			lqw.eq(ErpWarehouseProducts::getIsAssembled, queryForm.getIsAssembled());
//		}

        if (queryForm.getWarehouseId() != null) {
            lqw.eq(ErpWarehouseProducts::getWarehouseId, queryForm.getWarehouseId());
        }

        if (queryForm.getSkuStockId() != null && queryForm.getSkuStockId().compareTo(0L) > 0) {
            lqw.eq(ErpWarehouseProducts::getSkuStockId, queryForm.getSkuStockId());
        } else if (queryForm.getSkuStockId() == null) {
            lqw.isNull(ErpWarehouseProducts::getSkuStockId);
        }

        if (queryForm.getPrintStatus() != null) {
            lqw.eq(ErpWarehouseProducts::getPrintStatus, queryForm.getPrintStatus());
        }

        if (queryForm.getStockInId() != null) {
            lqw.eq(ErpWarehouseProducts::getStockInId, queryForm.getStockInId());
        }

        if (queryForm.getProductId() != null) {
            lqw.eq(ErpWarehouseProducts::getProductId, queryForm.getProductId());
        }


        if (queryForm.getStatus() != null) {
            lqw.eq(ErpWarehouseProducts::getStatus, queryForm.getStatus());
        }

        if (StringUtils.isBlank(queryForm.getOrderField())) {
            lqw.orderByDesc(ErpWarehouseProducts::getUpdateTime);
        } else if ("idAsc".equals(queryForm.getOrderField())) {
            lqw.orderByAsc(ErpWarehouseProducts::getId);
        }


        return super.list(lqw);
    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfo(Long warehouseId, Long productId, Long skuStockId) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {

            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);


            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);

            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getId);

            return super.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }

    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatus(Long warehouseId, Long productId, Long skuStockId, Integer status) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {

            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);

            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);
            lqw.eq(ErpWarehouseProducts::getStatus, status);

            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getId);

            return super.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }

    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatus(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {

            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);

            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getWarehouseSubId, warehouseSubId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);
            lqw.eq(ErpWarehouseProducts::getStatus, status);

            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getId);

            return super.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }

    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatusAndType(Long warehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        logger.info("getByProductInfoStatusAndType load===============");
        try {
            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);

            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);
            lqw.eq(ErpWarehouseProducts::getStatus, status);
            if(warehouseProductType != null){
                lqw.eq(ErpWarehouseProducts::getWarehouseProductType, warehouseProductType);
            }
            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getCreateTime);

            return super.list(lqw);

        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }
    }


    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatusAndType(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {
            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);

            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getWarehouseSubId, warehouseSubId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);
            lqw.eq(ErpWarehouseProducts::getStatus, status);
            if (warehouseProductType != null) {
                lqw.eq(ErpWarehouseProducts::getWarehouseProductType, warehouseProductType);
            }
            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getCreateTime);

            return this.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }
    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatusAndTypeNew(Long warehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {
            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
            ErpWarehouseProductsModel queryFrom = new ErpWarehouseProductsModel();
            queryFrom.setWarehouseId(warehouseId);
            queryFrom.setProductId(productId);
            queryFrom.setSkuStockId(skuStockId);
            queryFrom.setWarehouseProductType(warehouseProductType);

            return baseMapper.getListByQueryForm(queryFrom);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }
    }


    @Override
    public List<ErpWarehouseProducts> getByProductInfoStatusAndTypeNew(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {
            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
            ErpWarehouseProductsModel queryFrom = new ErpWarehouseProductsModel();
            queryFrom.setWarehouseId(warehouseId);
            queryFrom.setWarehouseSubId(warehouseSubId);
            queryFrom.setProductId(productId);
            queryFrom.setSkuStockId(skuStockId);
            queryFrom.setWarehouseProductType(warehouseProductType);

            return baseMapper.getListByQueryFormSub(queryFrom);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }
    }

    @Override
    public List<ErpWarehouseProducts> getReplaceRFID(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        if (warehouseId == null || productId == null) {
            return null;
        }
        try {
            CacheUtil.getLock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);
            lqw.eq(ErpWarehouseProducts::getIsReplace, WarehouseProductReplaceEnum.YES_REPLACE.getCode());
            lqw.eq(ErpWarehouseProducts::getStatus, status);
            if (warehouseSubId != null) {
                lqw.eq(ErpWarehouseProducts::getWarehouseSubId, warehouseSubId);
            }
            if (warehouseProductType != null) {
                lqw.eq(ErpWarehouseProducts::getWarehouseProductType, warehouseProductType);
            }
            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }
            lqw.orderByAsc(ErpWarehouseProducts::getCreateTime);

            return super.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        } finally {
            CacheUtil.unlock(WAREHOUSE_PRODUCTS_LOCK_KEY + warehouseId + productId);
        }
    }


    @Override
    public ErpWarehouseProducts getByRfid(String rfid) {
        if (StringUtils.isBlank(rfid)) {
            return null;
        }
        LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

        lqw.eq(ErpWarehouseProducts::getRfid, rfid);

        return super.getOne(lqw);
    }

    @Override
    public List<ErpWarehouseProducts> selectRfidList(ErpWarehouseProductsQueryForm queryForm) {
        int offset = (queryForm.getCurrentPage() - 1) * queryForm.getPageSize();
        queryForm.setOffset(offset);
        return this.baseMapper.selectRfidList(queryForm);
    }

    @Override
    public Integer countRfidList(ErpWarehouseProductsQueryForm queryForm) {
        return this.baseMapper.countRfidList(queryForm);
    }

    @Override
    public List<ErpWarehouseProducts> getByProductInfoByStockIn(Long stockInId, Long warehouseId, Long productId,
                                                                Long skuStockId) {
        try {
            if (warehouseId == null || productId == null) {
                return null;
            }

            LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

            lqw.eq(ErpWarehouseProducts::getStockInId, stockInId);
            lqw.eq(ErpWarehouseProducts::getWarehouseId, warehouseId);
            lqw.eq(ErpWarehouseProducts::getProductId, productId);

            if (skuStockId == null) {
                lqw.isNull(ErpWarehouseProducts::getSkuStockId);
            } else {
                lqw.eq(ErpWarehouseProducts::getSkuStockId, skuStockId);
            }

            return super.list(lqw);
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<ErpWarehouseProducts> getListByRfidList(List<String> rfidList) {
        if (rfidList == null || rfidList.size() == 0) {
            return new ArrayList<>();
        }
        return super.list(new LambdaQueryWrapper<ErpWarehouseProducts>().in(ErpWarehouseProducts::getRfid, rfidList));
    }

    @Override
    public List<ErpWarehouseProducts> getListByStockOutId(Long stockOutId) {
        return baseMapper.getListByStockOutId(stockOutId);
    }

    @Override
    public List<ErpWarehouseProducts> getListByStockOutIdAndProduct(Long stockOutId, Long productId, Long skuId) {
        return baseMapper.getListByStockOutIdAndProduct(stockOutId, productId, skuId);
    }

    @Override
    public List<ErpWarehouseProducts> getListByOrderItemId(Long orderId, Long orderItemId) {
        return baseMapper.getListByOrderItemId(orderId, orderItemId);
    }

    @Override
    public List<ErpWarehouseProducts> getListByOrderItemModel(Long orderId, Long orderItemId, Long productId, Long skuId) {
        return baseMapper.getListByOrderItemModel(orderId, orderItemId, productId, skuId);
    }

    @Override
    public List<WarehouseProductsDetailModel> getList(WarehouseProductsDetailModel warehouseProductsDetailModel) {
        List<WarehouseProductsDetailModel> warehouseProductsMapperList = baseMapper.getList(warehouseProductsDetailModel);
        warehouseProductsMapperList.forEach(detailModel -> {
            if (detailModel.getCombineStock() != null && detailModel.getCombineStock() > 0) {
                if (detailModel.getCostPrice() != null) {
                    detailModel.setSingleCostPrice(detailModel.getCostPrice().divide(new BigDecimal(detailModel.getCombineStock()), 2, RoundingMode.HALF_UP));
                }
            }
        });
        return warehouseProductsMapperList;
    }

    @Override
    public void updateProductWarehouse(Long toWarehouseId, String rfid) {
        ErpWarehouseProducts warehouseProducts = getByRfid(rfid);
        ErpWarehouseSub warehouseSub = erpWarehouseSubService.getOne(new LambdaQueryWrapper<ErpWarehouseSub>()
                .eq(ErpWarehouseSub::getWarehouseId, toWarehouseId)
                .eq(ErpWarehouseSub::getName, "默认子仓库"));
        warehouseProducts.setWarehouseId(toWarehouseId);
        warehouseProducts.setWarehouseSubId(warehouseSub.getId());
        warehouseProducts.setUpdateTime(new Date());
        baseMapper.updateById(warehouseProducts);
    }

    @Override
    public void updateProductWarehouseSub(Long toWarehouseId, Long toWarehouseSubId, String rfid) {
        ErpWarehouseProducts warehouseProducts = getByRfid(rfid);

        warehouseProducts.setWarehouseId(toWarehouseId);
        warehouseProducts.setWarehouseSubId(toWarehouseSubId);
        warehouseProducts.setUpdateTime(new Date());
        baseMapper.updateById(warehouseProducts);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ErpWarehouseProducts> freezeRfidListTwo(ErpInventory inventory, Integer salesInventory) {
        List<ErpWarehouseProducts> list = new ArrayList<>();
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            Date now = new Date();
            ErpWarehouseProducts erpWarehouseProducts;
            List<ErpWarehouseProducts> warehouseProductsList = getByProductInfoStatusAndType(inventory.getWarehouseId(), inventory.getProductId()
                    , inventory.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
            if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品找不到对应的RFID列表");
            }
            if (warehouseProductsList.size() < salesInventory) {
                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品待销售状态的RFID数量不足");
            }
            for (int i = 0; i < salesInventory; i++) {
                erpWarehouseProducts = warehouseProductsList.get(i);
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(原)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null);
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                erpWarehouseProducts.setUpdateTime(now);
                updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts, "增加销售库存(新)", RfidStatusLogOperateTypeEnum.ADD_SALES_INVENTORY.getCode(), null, logId);
                list.add(erpWarehouseProducts);
            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return list;
    }

    @Override
    public List<ErpWarehouseProducts> thawRfidList(ErpInventory inventory, Integer absSalesInventory) {
        List<ErpWarehouseProducts> list = new ArrayList<>();
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            Date now = new Date();
            ErpWarehouseProducts erpWarehouseProducts;
            List<ErpWarehouseProducts> warehouseProductsList = this.getNoOrderList(inventory.getWarehouseId(), inventory.getProductId()
                    , inventory.getSkuStockId(), WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
            if (warehouseProductsList == null || warehouseProductsList.size() == 0) {
                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品找不到对应的RFID列表");
            }
            if (warehouseProductsList.size() < absSalesInventory) {
                throw new RuntimeException("编号为：" + inventory.getProductId() + " 的商品已冻结状态的RFID数量不足");
            }

            for (int i = 0; i < absSalesInventory; i++) {
                erpWarehouseProducts = warehouseProductsList.get(i);
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "减少销售库存(原)", RfidStatusLogOperateTypeEnum.REDUCE_SALES_INVENTORY.getCode(), null);
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                erpWarehouseProducts.setUpdateTime(now);
                updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts, "减少销售库存(新)", RfidStatusLogOperateTypeEnum.REDUCE_SALES_INVENTORY.getCode(), null, logId);
                list.add(erpWarehouseProducts);
            }
        } catch (Exception e) {
            throw e;
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return list;
    }

    public List<ErpWarehouseProducts> getNoOrderList(Long WarehouseId, Long productId, Long skuStockId, Integer status, Integer warehouseProductType) {
        List<ErpWarehouseProducts> all = getByProductInfoStatusAndType(WarehouseId, productId, skuStockId, status, warehouseProductType);
        List<ErpWarehouseProducts> list = new ArrayList<>();
        for (ErpWarehouseProducts erpWarehouseProducts : all) {
            if (erpInventoryService.getOrderCountByWarehouseProductId(erpWarehouseProducts.getId()) < 1) {
                list.add(erpWarehouseProducts);
            }
        }
        return list;
    }

    @Override
    public List<ErpWarehouseProducts> getListByStockOutProduct(ErpRfidForm queryForm) {
        return baseMapper.getListByStockOutInfo(queryForm);
    }

    @Override
    public List<ErpWarehouseProducts> getListByOtherStockOut(ErpRfidForm queryForm) {
        return baseMapper.getListByOtherStockOut(queryForm);
    }

    @Override
    public List<ProductRfidModel> selectListByRfidForm(ErpRfidForm queryForm) {

        LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();

        if (queryForm.getProductCode() != null) {
            lqw.like(ErpWarehouseProducts::getProductCode, queryForm.getProductCode());
        }

        if (queryForm.getRfid() != null) {
            lqw.like(ErpWarehouseProducts::getRfid, queryForm.getRfid());
        }

        if (queryForm.getWarehouseProductsStatus() != null) {
            lqw.like(ErpWarehouseProducts::getStatus, queryForm.getWarehouseProductsStatus());
        }

        if (queryForm.getStockInBeginTime() != null) {
            lqw.ge(ErpWarehouseProducts::getStockInTime, queryForm.getStockInBeginTime());
        }

        if (queryForm.getStockInEndTime() != null) {
            lqw.le(ErpWarehouseProducts::getStockInTime, queryForm.getStockInEndTime());
        }

        if (queryForm.getCreateBeginTime() != null) {
            lqw.ge(ErpWarehouseProducts::getCreateTime, queryForm.getCreateBeginTime());
        }

        if (queryForm.getCreateEndTime() != null) {
            lqw.le(ErpWarehouseProducts::getCreateTime, queryForm.getCreateEndTime());
        }

        if (queryForm.getUpdateBeginTime() != null) {
            lqw.ge(ErpWarehouseProducts::getUpdateTime, queryForm.getUpdateBeginTime());
        }

        if (queryForm.getUpdateEndTime() != null) {
            lqw.le(ErpWarehouseProducts::getUpdateTime, queryForm.getUpdateEndTime());
        }


        if (queryForm.getSkuStockId() != null) {
            lqw.eq(ErpWarehouseProducts::getSkuStockId, queryForm.getSkuStockId());
        } else {
            lqw.isNull(ErpWarehouseProducts::getSkuStockId);
        }

        if (queryForm.getProductId() != null) {
            lqw.eq(ErpWarehouseProducts::getProductId, queryForm.getProductId());
        }

        if (queryForm.getStockInId() != null) {
            lqw.eq(ErpWarehouseProducts::getStockInId, queryForm.getStockInId());
        }

        List<ErpWarehouseProducts> warehouseProductList = super.list(lqw);

        List<ProductRfidModel> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(warehouseProductList)) {
            return list;
        }

        ProductRfidModel rfidModel;
        for (ErpWarehouseProducts warehouseProduct : warehouseProductList) {
            rfidModel = new ProductRfidModel();
            rfidModel.setRfid(warehouseProduct.getRfid());
            rfidModel.setProductCode(warehouseProduct.getProductCode());
            rfidModel.setStockInId(warehouseProduct.getStockInId());
            rfidModel.setStockInTime(warehouseProduct.getStockInTime());
            rfidModel.setWarehouseProductsStatus(warehouseProduct.getStatus());
            rfidModel.setCreateTime(warehouseProduct.getCreateTime());
            rfidModel.setUpdateTime(warehouseProduct.getUpdateTime());
            rfidModel.setCheckStatus(null);
            rfidModel.setStatus(warehouseProduct.getStatus());
            rfidModel.setRetypeTime(warehouseProduct.getRetypeTime());
            rfidModel.setPrintStatus(warehouseProduct.getPrintStatus());
            list.add(rfidModel);
        }

        return list;
    }

    /**
     * 获取需要打印RFID标签的列表
     * 1.重打类型为空并且打印状态为打印中的数据
     * 2.重打类型为是并且打印状态为打印中的数据
     *
     * @return erpWarehouseProductsList
     */
    @Override
    public List<ErpWarehouseProducts> getNeedPrintRfidList() {
        LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<ErpWarehouseProducts>()
                .and(wrapper -> wrapper.isNull(ErpWarehouseProducts::getRetypeStatus)
                        .eq(ErpWarehouseProducts::getPrintStatus, RfidPrintStatusEnum.PRINTING.getCode()))
                .or(wrapper -> wrapper.eq(ErpWarehouseProducts::getRetypeStatus, RfidRetypeStatusEnum.YES.getCode())
                        .eq(ErpWarehouseProducts::getPrintStatus, RfidPrintStatusEnum.PRINTING.getCode()));
        return super.list(lqw);
    }

    @Override
    public List<ErpWarehouseProducts> getListByConstituteRfid(Long constituteRfid) {
        return baseMapper.getListByConstituteId(constituteRfid, ConstituteTypeEnums.ASSEMBLE.getCode());
    }

    @Override
    public List<WarehouseProductModel> getListByConstituteId(Long constituteId, Integer type) {

        List<ErpWarehouseProducts> rfidList = baseMapper.getByConstituteId(constituteId, type);

        if (CollectionUtils.isEmpty(rfidList)) {
            return null;
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("constitute_id", constituteId);
        paramMap.put("type", type);
        List<ErpConstituteProductRfid> setList = erpConstituteProductRfidMapper.selectByMap(paramMap);

        ErpWarehouseProducts setProductRfid;
        Map<String, ErpWarehouseProducts> setRfid = new HashMap<>();
        WarehouseProductModel model;
        List<WarehouseProductModel> modelList = new ArrayList<>();
        for (ErpConstituteProductRfid productRfid : setList) {
            if (!setRfid.containsKey(String.valueOf(productRfid.getSetWarehouseProductId()))) {
                setProductRfid = baseMapper.selectById(productRfid.getSetWarehouseProductId());
                setRfid.put(String.valueOf(productRfid.getSetWarehouseProductId()), setProductRfid);
                model = new WarehouseProductModel();
                BeanUtils.copyProperties(setProductRfid, model);
                model.setConstitueDetailRfidLsit(getConstituteDetailRfidList(productRfid.getSetWarehouseProductId(), setList, rfidList));
                modelList.add(model);
            }
        }
        return modelList;
    }

    @Override
    public Integer getCountByProductInfoStatusAndType(Long WarehouseId, Long productId, Long skuId, Integer status, Integer warehouseProductType) {
        LambdaQueryWrapper<ErpWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpWarehouseProducts::getProductId, productId);
        queryWrapper.eq(ErpWarehouseProducts::getStatus, status);
        queryWrapper.eq(ErpWarehouseProducts::getWarehouseId, WarehouseId);
        queryWrapper.eq(ErpWarehouseProducts::getWarehouseProductType, warehouseProductType);
        if (skuId != null) {
            queryWrapper.eq(ErpWarehouseProducts::getSkuStockId, skuId);
        }
        return this.count(queryWrapper);
    }

    private List<ErpWarehouseProducts> getConstituteDetailRfidList(Long setWarehouseProductsId, List<ErpConstituteProductRfid> setList,
                                                                   List<ErpWarehouseProducts> rfidList) {

        List<ErpWarehouseProducts> list = new ArrayList<>();

        for (ErpConstituteProductRfid productRfid : setList) {
            if (productRfid.getSetWarehouseProductId().compareTo(setWarehouseProductsId) == 0) {
                for (ErpWarehouseProducts rfidRecord : rfidList) {
                    if (productRfid.getWarehouseProductId().compareTo(rfidRecord.getId()) == 0) {
                        list.add(rfidRecord);
                    }
                }
            }
        }


        return list;
    }

    @Override
    public Integer isProductSet(Long shopProductId) {
        return baseMapper.getProductTypeByProductId(shopProductId);
    }

    @Override
    public List<ErpWarehouseProducts> getListBySelfPickupStockOutId(Long stockOutId) {
        return baseMapper.getListBySelfPickupStockOutId(stockOutId);
    }

    @Override
    public List<ErpWarehouseProducts> getListBySelfWithdrawalStockInId(Long StockInId) {
        List<ErpWarehouseProducts> list = baseMapper.getListBySelfWithdrawalStockInId(StockInId);
        if (CollectionUtils.isEmpty(list)) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"找不到对应的RFID");
        }
        return list;
    }

    @Override
    public List<ErpWarehouseProducts> getListByReturnStockInId(Long stockInId) {
        List<ErpWarehouseProducts> list = baseMapper.getListByReturnStockInIdNew(stockInId);
        if (CollectionUtils.isEmpty(list)) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"找不到对应的RFID");
        }
        return list;
    }

    @Override
    public List<ProductRfidModel> selectListForStockIn(ErpRfidForm rfidForm) {

        List<ErpWarehouseProducts> warehouseProductList = baseMapper.selectListForStockIn(rfidForm);

        PageInfo<ErpWarehouseProducts> info = new PageInfo<>(warehouseProductList);


        Page<ProductRfidModel> list = new Page<>();
        if (CollectionUtils.isEmpty(warehouseProductList)) {
            return list;
        }

        ProductRfidModel rfidModel;
        for (ErpWarehouseProducts warehouseProduct : warehouseProductList) {
            rfidModel = new ProductRfidModel();
            rfidModel.setRfid(warehouseProduct.getRfid());
            rfidModel.setProductCode(warehouseProduct.getProductCode());
            rfidModel.setStockInId(warehouseProduct.getStockInId());
            rfidModel.setStockInTime(warehouseProduct.getStockInTime());
            rfidModel.setWarehouseProductsStatus(warehouseProduct.getStatus());
            rfidModel.setCreateTime(warehouseProduct.getCreateTime());
            rfidModel.setUpdateTime(warehouseProduct.getUpdateTime());
            rfidModel.setCheckStatus(null);
            rfidModel.setRetypeTime(warehouseProduct.getRetypeTime());
            rfidModel.setPrintStatus(warehouseProduct.getPrintStatus());
            rfidModel.setId(warehouseProduct.getId());
            list.add(rfidModel);
        }

        list.setTotal(info.getTotal());

        return list;
    }

    @Override
    public List<ErpWarehouseProducts> selectListForStockInNew(ErpRfidForm rfidForm) {

        return baseMapper.selectListForStockIn(rfidForm);
    }


    @Override
    public List<ProductRfidModel> selectListForStockOut(ErpRfidForm rfidForm) {

        List<ErpWarehouseProducts> warehouseProductList = selectListForStockOutNew(rfidForm);

        List<ProductRfidModel> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(warehouseProductList)) {
            return list;
        }

        ProductRfidModel rfidModel;
        for (ErpWarehouseProducts warehouseProduct : warehouseProductList) {
            rfidModel = new ProductRfidModel();
            rfidModel.setRfid(warehouseProduct.getRfid());
            rfidModel.setProductCode(warehouseProduct.getProductCode());
            rfidModel.setStockInId(warehouseProduct.getStockInId());
            rfidModel.setStockInTime(warehouseProduct.getStockInTime());
            rfidModel.setWarehouseProductsStatus(warehouseProduct.getStatus());
            rfidModel.setCreateTime(warehouseProduct.getCreateTime());
            rfidModel.setUpdateTime(warehouseProduct.getUpdateTime());
            rfidModel.setCheckStatus(null);
            rfidModel.setRetypeTime(warehouseProduct.getRetypeTime());
            rfidModel.setPrintStatus(warehouseProduct.getPrintStatus());
            list.add(rfidModel);
        }

        return list;
    }

    @Override
    public int getPrintCount(ErpRfidForm rfidForm) {
        LambdaQueryWrapper<ErpWarehouseProducts> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpWarehouseProducts::getStockInId, rfidForm.getStockInId())
                .eq(ErpWarehouseProducts::getPrintStatus, RfidPrintStatusEnum.NO_PRINTED.getCode());
        if (rfidForm.getProductId() != null) {
            lqw.eq(ErpWarehouseProducts::getProductId, rfidForm.getProductId());
        }
        if (rfidForm.getSkuStockId() != null) {
            lqw.eq(ErpWarehouseProducts::getSkuStockId, rfidForm.getSkuStockId());
        }
        return super.count(lqw);
    }

    @Override
    public List<ErpWarehouseProducts> selectListForStockOutNew(ErpRfidForm rfidForm) {
        return baseMapper.selectListForStockOut(rfidForm);
    }

    @Override
    public List<ShopOrderWarehouseProductsModel> getStockInSelWithdrawal(Long StockInId) {
        return baseMapper.getStockInSelWithdrawal(StockInId);
    }

    @Override
    public int replaceRfidByWarehouseProductsId(Long replaceRfid, Long toBeReplacedRfid) {
        return baseMapper.replaceRfidByWarehouseProductsId(replaceRfid, toBeReplacedRfid);
    }

    @Override
    public List<ErpWarehouseProducts> getListByInnerSaleStockOutId(Long stockOutId) {
        return baseMapper.getListByInnerSaleStockOutId(stockOutId);
    }

    @Override
    public List<ErpWarehouseProducts> getListByInnerSaleStockOutIdAndProduct(Long stockOutId, Long productId, Long sukId) {
        return baseMapper.getListByInnerSaleStockOutIdAndProduct(stockOutId, productId, sukId);
    }


    @Override
    public ErpWarehouseProducts getSetRfidBySingelRfid(String rfid) {
        return baseMapper.getSetRfidBySingelRfid(rfid);
    }

    @Override
    public ErpWarehouseProducts getSetRfidBySingleRfid(String rfid, Integer status) {
        return baseMapper.getSetRfidBySingleRfid(rfid, status);
    }

    @Override
    public Integer getCountBySetId(Long id) {
        return baseMapper.getCountBySetId(id);
    }

    @Override
    public List<ErpWarehouseProducts> getListBySetId(Long id) {
        return baseMapper.getListBySetId(id, ConstituteTypeEnums.ASSEMBLE.getCode());
    }

    @Override
    public List<ErpWarehouseProducts> getListBySetIdAndType(Long id, Integer type) {
        return baseMapper.getListBySetId(id, type);
    }


    @Override
    public void replaceActivityRfid(Integer type, Long outWarehouseProductId, Long beReplacedWarehouseProductId) {
        if (WarehouseProductTypeEnum.ACTIVITY.getCode().equals(type)) {
            logger.info("replaceActivityRfid ACTIVITY    out " + outWarehouseProductId + "   beReplace  " + beReplacedWarehouseProductId);
            baseMapper.replaceActivityWarehouseProducts(outWarehouseProductId, beReplacedWarehouseProductId);
        } else if (WarehouseProductTypeEnum.SECKILL.getCode().equals(type)) {
            logger.info("replaceActivityRfid SECKILL    out " + outWarehouseProductId + "   beReplace  " + beReplacedWarehouseProductId);
            baseMapper.replaceSeckillWarehouseProducts(outWarehouseProductId, beReplacedWarehouseProductId);
        }
    }


    @Override
    public void replaceOutOrderRfid(int stockOutType, Long outWarehouseProductId, String outRfid,
                                    Long beReplacedWarehouseProductId) {
        logger.info("SALE " + outWarehouseProductId + "   " + beReplacedWarehouseProductId);
        baseMapper.replaceShopOrderWarehouseProductsForOut(outWarehouseProductId, beReplacedWarehouseProductId);
        logger.info("SELF_PICKUP " + outWarehouseProductId + "   " + beReplacedWarehouseProductId);
        baseMapper.replaceShopOrderWarehouseProductsForSelfPickUpOut(outWarehouseProductId, beReplacedWarehouseProductId);
        logger.info("INNER_SALES " + outWarehouseProductId + "   " + beReplacedWarehouseProductId);
        baseMapper.replaceB2bOrderDetailRfidOut(outWarehouseProductId,outRfid, beReplacedWarehouseProductId);
    }

    @Override
    public int getOrderRfidCountByTakeDeliveryId(Long stockInId) {
        return baseMapper.getOrderRfidCountByTakeDeliveryId(stockInId);
    }

    @Override
    public List<ProductRfidModel> getReplaceProductList(ErpRfidForm rfidForm) {
        return baseMapper.getReplaceProductList(rfidForm);
    }

    @Override
    public Integer replaceConstituteRfid(Long oldId, Long newId, Integer type) {
        return baseMapper.replaceConstituteRfid(oldId, newId, type);
    }

    @Override
    public List<PrintWarehouseRfidModel> getWarehouseModel() {
        return baseMapper.getWarehouseModel();
    }

    @Override
    public List<ErpWarehouseProducts> getListByOrderReturnApplyId(Long returnApplyId) {
        return this.baseMapper.selectListByOrderReturnApplyId(returnApplyId);
    }

    @Override
    public void updateRfidStatusByShopOrderId(Long orderId, Integer status, Date updateTime) {
        this.baseMapper.updateStatusByShopOrderId(orderId, status, updateTime);
    }

    @Override
    public List<ErpWarehouseProducts> getListByWarehouseAndProductType(Long warehouseId, Long warehouseSubId, Integer productType) {
        return this.baseMapper.selectListByWarehouseAndProductType(warehouseId, warehouseSubId, productType);
    }

    @Override
    public List<ErpWarehouseProducts> getListByPrintBatchNumber(String printBatchNumber) {
        return this.baseMapper.getListByPrintBatchNumber(printBatchNumber);
    }

    @Override
    public List<ProductCountBySubWarehouseModel> productCountBySubWarehouse(ProductCountBySubWarehouseModel model) {
        return baseMapper.productCountBySubWarehouse(model);
    }

	@Override
	public BigDecimal getMaxInPrice(Integer warehouseType, Long productId, Long skuId) {
		return this.baseMapper.getMaxInPrice(warehouseType, productId, skuId);
	}

	@Override
	public BigDecimal getNewInPrice(Integer warehouseType, Long productId, Long skuId) {
		return this.baseMapper.getNewInPrice(warehouseType, productId, skuId);
	}

    @Override
    public List<ErpWarehouseProductsModel> getProductList(String[] rfids) {
        return baseMapper.getProductList(rfids);
    }

}
