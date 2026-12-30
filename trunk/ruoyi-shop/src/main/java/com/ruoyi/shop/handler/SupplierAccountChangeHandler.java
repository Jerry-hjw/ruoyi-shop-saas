package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ruoyi.common.enums.SupplierOriginalOrderTypeEnum;
import com.ruoyi.common.enums.SupplierProjectEnum;
import com.ruoyi.erp.common.enums.ShopProductType;
import com.ruoyi.erp.common.enums.StockOutTypeEnum;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.ShopOrderItemRfidModel;
import com.ruoyi.shop.model.ShopReturnOrderItemRfidModel;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopPortionReturnProductService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 供应商账户变动处理组件
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public final class SupplierAccountChangeHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(SupplierAccountChangeHandler.class);

//    private final IErpSupplierService supplierService;
    private final IErpSupplierAccountService supplierAccountService;
    private final IErpSupplierAccountChangeHistoryService supplierAccountChangeHistoryService;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopPortionReturnProductService shopReturnOrderItemService;
    private final IErpStockOutService erpStockOutService;
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;

    /**
     * 供应商【收款】流水
     */
    public synchronized void generatePayAccountChangeHistory(ShopOrder shopOrder) {

        // ① 获取订单商品详情
        List<ShopOrderItemRfidModel> orderItemRfidModelList = this.shopOrderItemService.getOrderItemRfidModelList(shopOrder.getId());

        // ② 构建 供应商：RFID对象列表 Map
        Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = this.getSupplierRfidListMap(orderItemRfidModelList);

        // ③ 构建流水List与更新账户余额
        List<ErpSupplierAccountChangeHistory> historyList = new ArrayList<>();
        List<ErpSupplierAccount> supplierAccountList = new ArrayList<>();
        for (Long supplierId : supplierRfidListMap.keySet()) {
            // 1、获取供应商商户
            ErpSupplierAccount supplierAccount = this.supplierAccountService.getOne(new LambdaQueryWrapper<ErpSupplierAccount>().eq(ErpSupplierAccount::getSupplierId, supplierId));

            // 2、计算此订单该供应商可获得的金钱
            BigDecimal supplierAmountTotal = this.calculateSupplierAmountTotal(supplierRfidListMap.get(supplierId));

            // 3、构建流水，并设置变动后余额到账户
            ErpSupplierAccountChangeHistory history = this.createSupplierAccountChangeHistory(supplierAccount, supplierAmountTotal,
                    SupplierProjectEnum.TRADE_COLLECTION.getCode(), SupplierOriginalOrderTypeEnum.ORDER.getCode(), shopOrder.getOrderSn());
            historyList.add(history);
            supplierAccountList.add(supplierAccount);
        }

        // ④ 更新账户余额 并 插入供应商流水
        this.supplierAccountService.updateBatchById(supplierAccountList);
        this.supplierAccountChangeHistoryService.saveBatch(historyList);

    }

    /**
     * key: __REDACTED_SECRET__
     * value: List<ErpWarehouseProducts>
     */
    private Map<Long, List<ErpWarehouseProducts>> getSupplierRfidListMap(List<ShopOrderItemRfidModel> orderItemRfidModelList) {
        Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = new HashMap<>(orderItemRfidModelList.size());
        for (ShopOrderItemRfidModel orderItemRfidModel : orderItemRfidModelList) {
            if (orderItemRfidModel.getWarehouseProductsList() != null && orderItemRfidModel.getWarehouseProductsList().size() > 0) {
                for (ErpWarehouseProducts warehouseProducts : orderItemRfidModel.getWarehouseProductsList()) {
                    List<ErpWarehouseProducts> mapList = supplierRfidListMap.get(warehouseProducts.getSupplierId());
                    if (mapList == null) {
                        mapList = new ArrayList<>();
                    }
                    mapList.add(warehouseProducts);
                    supplierRfidListMap.put(warehouseProducts.getSupplierId(), mapList);
                }
            }
        }
        return supplierRfidListMap;
    }

    private Map<Long, List<ErpWarehouseProducts>> getReturnSupplierRfidListMap(List<ShopReturnOrderItemRfidModel> returnOrderItemRfidModelList) {
        Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = new HashMap<>(returnOrderItemRfidModelList.size());
        for (ShopReturnOrderItemRfidModel orderItemRfidModel : returnOrderItemRfidModelList) {
            if (orderItemRfidModel.getWarehouseProductsList() != null && orderItemRfidModel.getWarehouseProductsList().size() > 0) {
                for (ErpWarehouseProducts warehouseProducts : orderItemRfidModel.getWarehouseProductsList()) {
                    List<ErpWarehouseProducts> mapList = supplierRfidListMap.get(warehouseProducts.getSupplierId());
                    if (mapList == null) {
                        mapList = new ArrayList<>();
                    }
                    mapList.add(warehouseProducts);
                    supplierRfidListMap.put(warehouseProducts.getSupplierId(), mapList);
                }
            }
        }
        return supplierRfidListMap;
    }

    private BigDecimal calculateSupplierAmountTotal(List<ErpWarehouseProducts> warehouseProductsList) {
        BigDecimal supplierAmount = BigDecimal.ZERO;
        for (ErpWarehouseProducts warehouseProducts : warehouseProductsList) {
            BigDecimal inPrice = warehouseProducts.getInPrice() == null ? BigDecimal.ZERO : warehouseProducts.getInPrice();
            supplierAmount = supplierAmount.add(inPrice);
        }
        return supplierAmount;
    }

    /**
     * 供应商【退款】流水
     */
    public synchronized void generateRefundAccountChangeHistory(ShopOrder shopOrder, ShopOrderReturnApply returnOrder) {

        // ① 获取【退款单】商品详情列表
        List<ShopReturnOrderItemRfidModel> returnOrderItemRfidModelList = this.shopReturnOrderItemService.getReturnOrderItemList(returnOrder.getId());

        // ② 构建 供应商：RFID对象列表 Map
        Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = this.getReturnSupplierRfidListMap(returnOrderItemRfidModelList);

        // ③ 构建【退款流水】List与更新账户余额
        List<ErpSupplierAccountChangeHistory> historyList = new ArrayList<>();
        List<ErpSupplierAccount> supplierAccountList = new ArrayList<>();
        for (Long supplierId : supplierRfidListMap.keySet()) {
            // 1、获取供应商商户
            ErpSupplierAccount supplierAccount = this.supplierAccountService.getOne(new LambdaQueryWrapper<ErpSupplierAccount>().eq(ErpSupplierAccount::getSupplierId, supplierId));

            // 2、计算此订单该供应商可获得的金钱
            BigDecimal returnSupplierAmountTotal = this.calculateSupplierAmountTotal(supplierRfidListMap.get(supplierId));

            // 3、构建流水，并设置变动后余额到账户
            ErpSupplierAccountChangeHistory history = this.createSupplierAccountChangeHistory(supplierAccount, returnSupplierAmountTotal.negate(),
                    SupplierProjectEnum.TRADE_COLLECTION_REFUND.getCode(), SupplierOriginalOrderTypeEnum.REFUND.getCode(), shopOrder.getOrderSn());
            historyList.add(history);
            supplierAccountList.add(supplierAccount);
        }

        // ④ 更新账户余额 并 插入供应商流水
        this.supplierAccountService.updateBatchById(supplierAccountList);
        this.supplierAccountChangeHistoryService.saveBatch(historyList);

    }


    private ErpSupplierAccountChangeHistory createSupplierAccountChangeHistory(ErpSupplierAccount supplierAccount, BigDecimal changeAmount, Integer projectType, Integer originalOrderType, String orderNumber) {

        ErpSupplierAccountChangeHistory history = new ErpSupplierAccountChangeHistory();
        history.setSupplierAccountId(supplierAccount.getId());
        history.setProject(projectType);
        history.setOriginalOrderType(originalOrderType);
        history.setOriginalNo(orderNumber);
        history.setCreateTime(new Date());
        history.setSerialNo(String.valueOf(IdWorker.getId()));

        // 变动前金额：供应商账户的可用余额
        history.setBeforeChangeAmount(supplierAccount.getAvailableBalance());

        if (changeAmount.signum() > 0) {
            // 存入金额
            history.setDepositedAmount(changeAmount);
        } else {
            // 支出金额
            history.setWithdrawalAmount(changeAmount);
        }

        // 变动后金额
        history.setAfterChangeAmount(supplierAccount.getAvailableBalance().add(changeAmount));

        // 更新系统账户可用余额
        supplierAccount.setAvailableBalance(history.getAfterChangeAmount());

        return history;
    }

    /**
     * 根据出仓单生成供应商流水
     * @param stockOutModel
     */
    public void supplierCollectionFlow(StockOutModel stockOutModel) {
        ErpStockOut stockOut = erpStockOutService.getById(stockOutModel.getId());
        List<StockOutDetailModel> stockOutDetailModelList = erpStockOutDetailMapper.getDetail(stockOut.getId());
        int originalOrderType = SupplierOriginalOrderTypeEnum.ORDER.getCode();
        String originalNumber = stockOut.getDeliveryOutBillNumber();
        if (stockOut.getStockOutType() == StockOutTypeEnum.INNER_SALES.getCode()) {
            originalOrderType = SupplierOriginalOrderTypeEnum.B2B_ORDER.getCode();
        }
        if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()) {
            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(Long.valueOf(stockOut.getDeliveryOutBillNumber()));
            if (takeDeliveryRecord != null) {
                originalNumber = takeDeliveryRecord.getOrderSn();
            }
        }
        if (stockOutDetailModelList != null && stockOutDetailModelList.size() > 0) {
            //① 构建 供应商：RFID对象列表 Map
            Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = buildSupplierRfidListMap(stockOutDetailModelList);
            // ② 构建流水List与更新账户余额
            List<ErpSupplierAccountChangeHistory> historyList = new ArrayList<>();
            List<ErpSupplierAccount> supplierAccountList = new ArrayList<>();
            try {
                for (Long supplierId : supplierRfidListMap.keySet()) {
                    // 1、获取供应商商户
                    ErpSupplierAccount supplierAccount = this.supplierAccountService.getOne(new LambdaQueryWrapper<ErpSupplierAccount>().eq(ErpSupplierAccount::getSupplierId, supplierId));
                    // 2、计算此订单该供应商可获得的金钱
                    BigDecimal supplierAmountTotal = calculateSupplierAmountTotal(supplierRfidListMap.get(supplierId));
                    // 3、构建流水，并设置变动后余额到账户
                    ErpSupplierAccountChangeHistory history = createSupplierAccountChangeHistory(supplierAccount, supplierAmountTotal,
                            SupplierProjectEnum.TRADE_COLLECTION.getCode(), originalOrderType, originalNumber);
                    historyList.add(history);
                    supplierAccountList.add(supplierAccount);
                }
                // ③ 更新账户余额 并 插入供应商流水
                if (supplierAccountList.size() > 0) {
                    supplierAccountService.updateBatchById(supplierAccountList);
                }
                if (historyList.size() > 0) {
                    supplierAccountChangeHistoryService.saveBatch(historyList);
                }
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
            }
        }
    }

    private Map<Long, List<ErpWarehouseProducts>> buildSupplierRfidListMap(List<StockOutDetailModel> stockOutDetailModelList) {
        List<String> rfidList = new ArrayList<>();
        for (StockOutDetailModel detailModel : stockOutDetailModelList) {
            if (detailModel.getRfidList() != null && detailModel.getRfidList().size() > 0) {
                if (!ShopProductType.COMBINPRODUCT.getCode().equals(erpWarehouseProductsService.isProductSet(detailModel.getProductId()))) {
                    for (ErpStockOutDetailRfid detailRfid : detailModel.getRfidList()) {
                        rfidList.add(detailRfid.getRfid());
                    }
                } else {
                    for (ErpStockOutDetailRfid detailRfid : detailModel.getRfidList()) {
                        ErpWarehouseProducts warehouseProducts = erpWarehouseProductsService.getByRfid(detailRfid.getRfid());
                        if (warehouseProducts != null) {
                            List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.getListBySetId(warehouseProducts.getId());
                            if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
                                for (ErpWarehouseProducts warehouseProduct : warehouseProductsList) {
                                    rfidList.add(warehouseProduct.getRfid());
                                }
                            }
                        }
                    }
                }
            }
        }
        Map<Long, List<ErpWarehouseProducts>> supplierRfidListMap = new HashMap<>(rfidList.size());
        if (rfidList.size() > 0) {
            for (String rfid : rfidList) {
                ErpWarehouseProducts warehouseProducts = erpWarehouseProductsService.getByRfid(rfid);
                List<ErpWarehouseProducts> mapList = supplierRfidListMap.get(warehouseProducts.getSupplierId());
                if (mapList == null) {
                    mapList = new ArrayList<>();
                }
                mapList.add(warehouseProducts);
                supplierRfidListMap.put(warehouseProducts.getSupplierId(), mapList);
            }
        }
        return supplierRfidListMap;
    }
}




