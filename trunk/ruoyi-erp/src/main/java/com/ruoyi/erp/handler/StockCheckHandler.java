package com.ruoyi.erp.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.erp.common.exception.CheckException;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.CheckDetailModel;
import com.ruoyi.model.CheckModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 盘点 handler
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class StockCheckHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(StockCheckHandler.class);

    private final IErpStockCheckDetailRfidService checkDetailRfidService;
    private final IErpStockAdjustService stockAdjustService;
    private final IErpStockAdjustDetailService stockAdjustDetailService;
    private final IErpCheckLackAdjustRfidService checkLackAdjustRfidService;
    private final IErpConstituteService constituteService;
    private final IErpShopProductService productService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final IErpStockCheckService stockCheckService;
    private final IErpWarehouseSubService warehouseSubService;
    private final IErpWarehouseService warehouseService;
    private final IErpStockCheckDetailService stockCheckDetailService;
    private final IErpSubInventoryService erpSubInventoryService;

    /**
     * 盘点审核通过
     */
    public synchronized void checkApproval(Long checkId, Long userId) {

        // ① 校验并获取盘点单
        ErpStockCheck erpStockCheck = this.getAndValidateStockCheck(checkId);

        // ② 校验是否存在【冻结】【待出货】【套装单品】缺失的商品
        this.validateLackRfid(checkId);

        // ③ 根据盘点单获取详情列表
        List<CheckDetailModel> detailList = this.getDetailModelListByCheckId(checkId);

        // ④ 获取需要调节的商品List，设置
        Map<String, Object> resultMap = this.getMapByCheckDetailList(detailList);

        // ⑤ 若有需要调节的商品，则生成调节单与详情
        ErpStockAdjust stockAdjust = this.createAdjustForm((List<ErpStockAdjustDetail>) resultMap.get("adjustDetailList"), erpStockCheck, userId);

        // ⑥ 更新子库存的上次盘点数
        //this.inventoryService.updateBatchById((List<ErpInventory>) resultMap.get("inventoryList"));
        erpSubInventoryService.updateBatchById((List<ErpSubInventory>) resultMap.get("inventoryList"));

        // ⑦ 保存盘点缺失的 RFID
        List<String> checkLackRfidList = (List<String>) resultMap.get("checkLackRfidList");
        if (checkLackRfidList != null && checkLackRfidList.size() > 0) {
            List<ErpCheckLackAdjustRfid> checkLackAdjustRfidList = new ArrayList<>();
            ErpCheckLackAdjustRfid checkLackAdjustRfid;
            for (String rfid : checkLackRfidList) {
                checkLackAdjustRfid = new ErpCheckLackAdjustRfid();
                checkLackAdjustRfid.setRfid(rfid);
                checkLackAdjustRfid.setStockAdjustId(stockAdjust.getId());
                checkLackAdjustRfidList.add(checkLackAdjustRfid);
            }
            this.checkLackAdjustRfidService.saveBatch(checkLackAdjustRfidList);
        }

        // ⑧ 更新盘点单
        erpStockCheck.setStatus(ErpStockCheckStatusEnum.COMPLETED.getCode());
        erpStockCheck.setApproveTime(new Date());
        erpStockCheck.setApprover(userId);
        erpStockCheck.setAdjustId(stockAdjust == null ? null : stockAdjust.getId());
        this.stockCheckService.updateById(erpStockCheck);

    }

    /**
     * 构建盘点单
     */
    public synchronized ErpStockCheck constructCheckForm(Long warehouseId, Long warehouseSubId, String remark, Long creator) {

        logger.info("~~~~~~~~~~~~~~~~~~~ StockCheckHandler constructCheckForm BEGIN ~~~~~~~~~~~~~~~~~~~");
        long allBeginTime = new Date().getTime();

        // ① 校验：判断仓库是否存在待审批的盘点单
        long beginTime = new Date().getTime();
        this.checkWarehouse(warehouseId, warehouseSubId);
        long endTime = new Date().getTime();
        logger.info("校验时间--------------------------------------------------------------" + (endTime - beginTime));

        // ② 创建盘点单
        beginTime = new Date().getTime();
        ErpStockCheck stockCheck = this.createErpStockCheck(warehouseId, warehouseSubId, remark, creator);
        endTime = new Date().getTime();
        logger.info("创建盘点单时间--------------------------------------------------------------" + (endTime - beginTime));

        // ③ 装配MAP【key: __REDACTED_SECRET__ 【key:__REDACTED_SECRET__,locked,assembled value: List<ErpWarehouseProducts>】】
        beginTime = new Date().getTime();
        Map<String, Map<String, List<ErpWarehouseProducts>>> warehouseProductsListMap = this.getWarehouseProductsListMap(warehouseId, warehouseSubId);
        endTime = new Date().getTime();
        logger.info("装配MAP时间--------------------------------------------------------------" + (endTime - beginTime));

        // ④ 创建盘点单详情与RFID
        beginTime = new Date().getTime();
        this.createCheckDetailAndRfid(stockCheck.getId(), warehouseProductsListMap);
        endTime = new Date().getTime();
        logger.info("创建盘点单详情与RFID时间--------------------------------------------------------------" + (endTime - beginTime));

        long allEndTime = new Date().getTime();
        logger.info("创建盘点总耗时--------------------------------------------------------------" + (allEndTime - allBeginTime));

        logger.info("~~~~~~~~~~~~~~~~~~~ StockCheckHandler constructCheckForm END ~~~~~~~~~~~~~~~~~~~");
        return stockCheck;
    }

    private void createCheckDetailAndRfid(Long checkId, Map<String, Map<String, List<ErpWarehouseProducts>>> warehouseProductsListMap) {
        ErpStockCheckDetail checkDetail;
        List<ErpStockCheckDetailRfid> stockCheckDetailRfidList = new ArrayList<>();
        Date updateTime = new Date();
        for (String productSkuId : warehouseProductsListMap.keySet()) {

            long beginTime = new Date().getTime();
            Map<String, List<ErpWarehouseProducts>> innerMap = warehouseProductsListMap.get(productSkuId);
            long endTime = new Date().getTime();
            logger.info("获取Map时间--------------------------------------------------------------" + (endTime - beginTime));

            checkDetail = new ErpStockCheckDetail();
            checkDetail.setStockCheckId(checkId);
            checkDetail.setProductId(innerMap.get("all").get(0).getProductId());
            checkDetail.setSkuStockId(innerMap.get("all").get(0).getSkuStockId());
            checkDetail.setUnitId(innerMap.get("all").get(0).getUnitId());
            checkDetail.setTheoryQuantity(innerMap.get("toSale").size());
            checkDetail.setTheoryLockQuantity(innerMap.get("locked").size());
            checkDetail.setTheoryConstituteQuantity(innerMap.get("assembled").size());
            checkDetail.setActualQuantity(0);
            checkDetail.setActualLockQuantity(0);
            checkDetail.setActualConstituteQuantity(0);
            checkDetail.setDifferentlQuantity(checkDetail.getActualQuantity() - checkDetail.getTheoryQuantity());
            checkDetail.setDifferentLockQuantity(checkDetail.getActualLockQuantity() - checkDetail.getTheoryLockQuantity());
            checkDetail.setDifferentConstituteQuantity(checkDetail.getActualConstituteQuantity() - checkDetail.getTheoryConstituteQuantity());

            beginTime = new Date().getTime();
            this.stockCheckDetailService.save(checkDetail);
            endTime = new Date().getTime();
            logger.info("保存Detail时间--------------------------------------------------------------" + (endTime - beginTime));

            beginTime = new Date().getTime();
            this.addCheckDetailRfid(updateTime, stockCheckDetailRfidList, checkDetail.getId(), innerMap.get("all"));
            endTime = new Date().getTime();
            logger.info("RFID list Size：" + innerMap.get("all").size() + "，ADD RFID时间--------------------------------------------------------------" + (endTime - beginTime));

        }

        long saveRfidBegin = new Date().getTime();
        if (stockCheckDetailRfidList.size() > 0) {
            this.checkDetailRfidService.saveBatch(stockCheckDetailRfidList);
        }
        long saveRfidEnd = new Date().getTime();
        logger.info("RFID list Size：" + stockCheckDetailRfidList.size() + "，save batch RFID 耗时--------------------------------------------------------------" + (saveRfidEnd - saveRfidBegin));

    }

    private void addCheckDetailRfid(Date updateTime, List<ErpStockCheckDetailRfid> stockCheckDetailRfidList, Long checkDetailId, List<ErpWarehouseProducts> warehouseProductsList) {
        ErpStockCheckDetailRfid checkDetailRfid;
        for (ErpWarehouseProducts o : warehouseProductsList) {
            checkDetailRfid = new ErpStockCheckDetailRfid();
            checkDetailRfid.setStockCheckDetailId(checkDetailId);
            checkDetailRfid.setRfid(o.getRfid());
            checkDetailRfid.setCheckStatus(ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode());
            checkDetailRfid.setUpdateTime(updateTime);
            stockCheckDetailRfidList.add(checkDetailRfid);
        }
    }

    private Map<String, Map<String, List<ErpWarehouseProducts>>> getWarehouseProductsListMap(Long warehouseId, Long warehouseSubId) {
        Map<String, Map<String, List<ErpWarehouseProducts>>> warehouseProductsListMap = new HashMap<>();
        List<ErpWarehouseProducts> warehouseProductsList = this.warehouseProductsService.getListByWarehouseAndProductType(warehouseId, warehouseSubId, ShopProductType.SINGPRODUCT.getCode());
        if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
            for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
                String key = this.getMapKey(warehouseProducts.getProductId(), warehouseProducts.getSkuStockId());
                Map<String, List<ErpWarehouseProducts>> innerMap = warehouseProductsListMap.get(key) == null ? new HashMap<>() : warehouseProductsListMap.get(key);
                List<ErpWarehouseProducts> toSaleList = innerMap.get("toSale") == null ? new ArrayList<>() : innerMap.get("toSale");
                List<ErpWarehouseProducts> lockedList = innerMap.get("locked") == null ? new ArrayList<>() : innerMap.get("locked");
                List<ErpWarehouseProducts> assembledList = innerMap.get("assembled") == null ? new ArrayList<>() : innerMap.get("assembled");
                List<ErpWarehouseProducts> allList = innerMap.get("all") == null ? new ArrayList<>() : innerMap.get("all");

                if (warehouseProducts.getStatus() == WarehouseProductsStatusEnum.TO_SALE.getCode().intValue()) {
                    toSaleList.add(warehouseProducts);
                }
                if (warehouseProducts.getStatus() == WarehouseProductsStatusEnum.LOCKED.getCode().intValue() || warehouseProducts.getStatus() == WarehouseProductsStatusEnum.TO_OUT.getCode().intValue()) {
                    lockedList.add(warehouseProducts);
                }
                if (warehouseProducts.getStatus() == WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
                    assembledList.add(warehouseProducts);
                }
                allList.add(warehouseProducts);

                innerMap.put("toSale", toSaleList);
                innerMap.put("locked", lockedList);
                innerMap.put("assembled", assembledList);
                innerMap.put("all", allList);
                warehouseProductsListMap.put(key, innerMap);
            }
        } else {
            throw new ApiException(PosApiErrorCode.CODE_2015.getCode(), PosApiErrorCode.CODE_2015.getMessage());
        }
        return warehouseProductsListMap;
    }

    private String getMapKey(Long productId, Long skuStockId) {
        return productId + "_" + (skuStockId == null ? "null" : skuStockId);
    }

    private ErpStockCheck createErpStockCheck(Long warehouseId, Long warehouseSubId, String remark, Long creator) {
        ErpStockCheck erpStockCheck = new ErpStockCheck();
        erpStockCheck.setWarehouseId(warehouseId);
        erpStockCheck.setWarehouseSubId(warehouseSubId);
        erpStockCheck.setCheckTime(new Date());
        erpStockCheck.setCreator(creator);
        erpStockCheck.setStatus(ErpStockCheckStatusEnum.CREATED.getCode());
        erpStockCheck.setRemark(remark);
        this.stockCheckService.save(erpStockCheck);
        return erpStockCheck;
    }

    private void checkWarehouse(Long warehouseId, Long warehouseSubId) {
        if (warehouseId == null) {
            throw new ApiException(PosApiErrorCode.CODE_8001.getCode(), PosApiErrorCode.CODE_8001.getMessage());
        }
        if (warehouseSubId == null) {
            throw new ApiException(PosApiErrorCode.CODE_8001.getCode(), "上送的子仓库ID不能为空");
        }

        List<ErpStockCheck> checkList = this.stockCheckService.list(new LambdaQueryWrapper<ErpStockCheck>()
                .eq(ErpStockCheck::getWarehouseId, warehouseId)
                .eq(ErpStockCheck::getWarehouseSubId, warehouseSubId)
                .eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.CREATED.getCode()));

        if (checkList != null && checkList.size() > 0) {
            for (ErpStockCheck check : checkList) {
                if (check.getStatus() == ErpStockCheckStatusEnum.CREATED.getCode().intValue()) {
                    ErpWarehouse erpWarehouse = this.warehouseService.getById(warehouseId);
                    ErpWarehouseSub warehouseSub = this.warehouseSubService.getById(warehouseSubId);
                    throw new ApiException(PosApiErrorCode.CODE_2019.getCode(), "已存在待审批盘点单，无法新创建。" + "仓库名：" + erpWarehouse.getName() + "，" + "子仓库名：" + warehouseSub.getName());
                }
            }
        }
    }

    private ErpStockCheck getAndValidateStockCheck(Long checkId) {
        if (checkId == null) {
            throw new RuntimeException("盘点单编号不能为空");
        }
        ErpStockCheck erpStockCheck = this.stockCheckService.getById(checkId);
        if (erpStockCheck == null) {
            throw new RuntimeException("找不到盘点单，编号为：" + checkId);
        }
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseService.getWarehouseType(erpStockCheck.getWarehouseId()))) {
            throw new RuntimeException("保税仓不能进行盘点操作");
        }
        return erpStockCheck;
    }

    private void validateLackRfid(Long checkId) {
        List<String> lackLockRfidList = new ArrayList<>();
        List<String> lackAssembledProductList = new ArrayList<>();

        ErpRfidForm queryForm = new ErpRfidForm();
        queryForm.setCheckId(checkId);
        List<ProductRfidModel> productRfidModelList = this.checkDetailRfidService.getProductRfidModelList(queryForm);
        if (productRfidModelList != null && productRfidModelList.size() > 0) {
            for (ProductRfidModel o : productRfidModelList) {
                if (o.getCheckStatus() == ErpStockCheckDetailRfidCheckStatusEnum.UNCHECK.getCode().intValue()) {
                    if (o.getWarehouseProductsStatus() == WarehouseProductsStatusEnum.LOCKED.getCode().intValue()) {
                        lackLockRfidList.add(o.getProductCode());
                    }
                    if (o.getWarehouseProductsStatus() == WarehouseProductsStatusEnum.TO_OUT.getCode().intValue()) {
                        lackLockRfidList.add(o.getProductCode());
                    }
                    if (o.getWarehouseProductsStatus() == WarehouseProductsStatusEnum.ASSEMBLED.getCode().intValue()) {
                        ErpWarehouseProducts warehouseProducts = this.warehouseProductsService.getByRfid(o.getRfid());
                        List<ErpConstitute> constituteList = this.constituteService.getCombineListBySingleRfid(warehouseProducts.getId());
                        if (constituteList != null && constituteList.size() > 0) {
                            ErpShopProduct product = this.productService.getById(constituteList.get(0).getCombineId());
                            String productSn = product.getProductSn();
                            if (!lackAssembledProductList.contains(productSn)) {
                                lackAssembledProductList.add(productSn);
                            }
                        }
                    }
                }
            }
        }

        // 存在【已被组装】缺失的商品，请先进行拆装
        if (lackAssembledProductList.size() > 0) {
            throw new CheckException("组装缺失", lackAssembledProductList, 567);
        }

        // 存在【冻结】缺失的商品，请先进行【冻结替换】
        if (lackLockRfidList.size() > 0) {
            throw new CheckException("冻结缺失", lackLockRfidList, 567);
        }

    }

    private List<CheckDetailModel> getDetailModelListByCheckId(Long checkId) {
        CheckModel queryForm = new CheckModel();
        queryForm.setId(checkId);
        List<CheckDetailModel> detailList = this.stockCheckDetailService.getCheckDetailModelByCheckId(queryForm);
        if (detailList == null || detailList.size() == 0) {
            throw new RuntimeException("找不到盘点单详情，盘点单ID为：" + checkId);
        }
        return detailList;
    }

    private Map<String, Object> getMapByCheckDetailList(List<CheckDetailModel> checkDetailModelList) {
        Map<String, Object> resultMap = new HashMap<>(3);

        List<ErpStockAdjustDetail> adjustDetailList = new ArrayList<>();
        ErpStockAdjustDetail adjustDetail;

        List<ErpSubInventory> inventoryList = new ArrayList<>();
        ErpSubInventory inventory;

        List<String> checkLackRfidList = new ArrayList<>();

        if (checkDetailModelList != null && checkDetailModelList.size() > 0) {
            for (CheckDetailModel detailModel : checkDetailModelList) {

                // ① 设置需要调节的LIST（冻结商品盘点存在盘盈盘亏的不创建调节单）
                int differentQuantity = detailModel.getDifferentlQuantity() == null ? 0 : detailModel.getDifferentlQuantity();
//                int differentLockQuantity = detailModel.getDifferentLockQuantity() == null ? 0 : detailModel.getDifferentLockQuantity();
                int differentConstituteQuantity = detailModel.getDifferentConstituteQuantity() == null ? 0 : detailModel.getDifferentConstituteQuantity();

                if (differentQuantity < 0 || differentConstituteQuantity < 0) {
                    adjustDetail = new ErpStockAdjustDetail();
                    adjustDetail.setSkuStockId(detailModel.getSkuStockId());
                    adjustDetail.setProductId(detailModel.getProductId());
                    adjustDetail.setUnitId(detailModel.getUnitId());
                    adjustDetail.setAdjustNumber(differentQuantity + differentConstituteQuantity);
                    adjustDetailList.add(adjustDetail);

                    // 保存没盘点到的 RFID
                    List<ErpStockCheckDetailRfid> checkDetailRfidList = this.checkDetailRfidService.list(
                            new LambdaQueryWrapper<ErpStockCheckDetailRfid>()
                                    .eq(ErpStockCheckDetailRfid::getStockCheckDetailId, detailModel.getId())
                                    .eq(ErpStockCheckDetailRfid::getCheckStatus, 0) // 未盘点到
                    );
                    if (checkDetailRfidList != null && checkDetailRfidList.size() > 0) {
                        for (ErpStockCheckDetailRfid checkDetailRfid : checkDetailRfidList) {
                            checkLackRfidList.add(checkDetailRfid.getRfid());
                        }
                    }
                }

                // ② 设置库存LIST（更新上次盘点数，未持久化）
                inventory = erpSubInventoryService.getSubInventory(detailModel.getWarehouseId()
                        , detailModel.getWarehouseSubId(),
                        detailModel.getProductId(),
                        detailModel.getSkuStockId());
                if (inventory != null) {
                    inventory.setLastCheckQuantity(detailModel.getActualQuantity() == null ? 0 : detailModel.getActualQuantity());
                    inventory.setLastCheckLockQuantity(detailModel.getActualLockQuantity() == null ? 0 : detailModel.getActualLockQuantity());
                    inventory.setLastCheckConstituteQuantity(detailModel.getActualConstituteQuantity() == null ? 0 : detailModel.getActualConstituteQuantity());
                    inventoryList.add(inventory);
                }
            }
        }

        resultMap.put("adjustDetailList", adjustDetailList);
        resultMap.put("inventoryList", inventoryList);
        resultMap.put("checkLackRfidList", checkLackRfidList);

        return resultMap;
    }

    private ErpStockAdjust createAdjustForm(List<ErpStockAdjustDetail> needAdjustList, ErpStockCheck stockCheck, Long userId) {
        ErpStockAdjust stockAdjust = null;
        if (needAdjustList != null && needAdjustList.size() > 0) {
            stockAdjust = new ErpStockAdjust();
            stockAdjust.setRemark("来源：[盘点单] 盘点单号:" + stockCheck.getId());
            stockAdjust.setWarehouseId(stockCheck.getWarehouseId());
            stockAdjust.setWarehouseSubId(stockCheck.getWarehouseSubId());
            stockAdjust.setStatus(ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode());
            stockAdjust.setCreator(userId);
            stockAdjust.setApprover(userId);
            stockAdjust.setApproveTime(new Date());
            stockAdjust.setCheckId(stockCheck.getId());
            this.stockAdjustService.save(stockAdjust);
            for (ErpStockAdjustDetail adjustDetail : needAdjustList) {
                adjustDetail.setStockAdjustId(stockAdjust.getId());
                this.stockAdjustDetailService.save(adjustDetail);
            }
        }
        return stockAdjust;
    }

}




