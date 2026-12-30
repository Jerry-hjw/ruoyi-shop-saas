package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.mapper.ErpShopProductMapper;
import com.ruoyi.erp.mapper.ErpStockInMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.model.ShopCombinModel;
import com.ruoyi.model.StockInModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.service.impl.ErpStockInServiceImpl;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.model.domain.*;
import com.ruoyi.shop.common.enums.OrderWarehoustProductRefundTypeEnum;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderWarehouseProductsService;
import com.ruoyi.shop.tools.TakeDeliveryTools;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 进仓
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class StockInHandler extends Handler {

    private final Logger log = LoggerFactory.getLogger(StockInHandler.class);
    private final IErpStockInDetailService iErpStockInDetailService;
    private final ErpStockInMapper erpStockInMapper;
    private final IErpPurchaseOrderDeliveryDetailService erpPurchaseOrderDeliveryDetailService;
    private final ErpShopProductMapper productMapper;
    private final ErpStockOutMapper stockOutMapper;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IErpPurchaseOrderDeliveryService erpPurchaseOrderDeliveryService;
    private final IErpStockInDetailRfidService erpStockInDetailRfidService;
    private final IErpConstituteService erpConstituteService;
    private final RfidStatusLogTools rfidStatusLogTools;
    private final IErpRfidStatusLogService rfidStatusLogService;
    private final IErpPurchaseOrderService erpPurchaseOrderService;
    private final IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    private final IErpStockInDetailService erpStockInDetailService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IErpCompositeDisassembleService erpCompositeDisassembleService;
    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;
    private final IShopOrderItemService shopOrderItemService;
    private final InventoryHandler inventoryHandler;
    private final IErpB2bPurchaseOrderService erpB2bPurchaseOrderService;
    private final IErpInventoryService erpInventoryService;

    @Transactional(rollbackFor = Exception.class)
    public void handleStockIn(StockInModel model, List<ErpWarehouseProducts> rfidList, Integer takeDeliveryRecordStatus) throws Exception {
        ErpStockIn stockIn = erpStockInMapper.selectById(model.getStockInId());

        if (stockIn == null) {
            throw new Exception("Stock In Form not found : " + model.getStockInId());
        }
        if (stockIn.getStatus() != StockInStatusEnum.APPROVED.getCode()) {
            throw new Exception("Stock In Form status had not been approved : " + model.getStockInId());
        }

        stockIn.setCompleteTime(model.getCompleteTime());
        stockIn.setStatus(StockInStatusEnum.COMPETED.getCode());
        stockIn.setTerminalNumber(model.getTerminalNumber());
        stockIn.setPosOperator(model.getPosOperator());

        erpStockInMapper.updateById(stockIn);

        log.info("begin to update inventory data for stockIn : " + stockIn.getId());
        // 进仓，更新库存数量和插入库存流水
        List<ErpInventory> listInventory = updateInventoryAndInsertHistory(stockIn);


        List<ErpWarehouseProducts> warehouseProductList;
        if (StockInTypeEnum.OTHER.getCode() == stockIn.getInType()) {
            log.info("begin to update rfid data for other type stockIn : " + stockIn.getId());
            warehouseProductList = updateStockInCompleteRfid(stockIn, listInventory, rfidList, takeDeliveryRecordStatus);
            List<ErpStockInDetail> erpStockInDetailList = iErpStockInDetailService.getStockInDetailByStockInId(stockIn.getId());
            log.info("save ErpStockInDetailRfid record when stockInType is OTHER...");
            List<ErpStockInDetailRfid> detailRfidList = new ArrayList<>();
            for (ErpStockInDetail detail : erpStockInDetailList) {
                for (ErpWarehouseProducts warehouseProducts : warehouseProductList) {
                    if (detail.getProductId().compareTo(warehouseProducts.getProductId()) == 0
                            && ((detail.getSkuStockId() == null && warehouseProducts.getSkuStockId() == null)
                            || detail.getSkuStockId().compareTo(warehouseProducts.getSkuStockId()) == 0)) {
                        detailRfidList.add(new ErpStockInDetailRfid(detail.getId(), warehouseProducts.getRfid(), warehouseProducts.getId()));
                    }
                }
            }
            erpStockInDetailRfidService.saveBatch(detailRfidList, 100);
        } else {
            log.info("begin to update rfid data for other type stockIn : " + stockIn.getId());
            ErpRfidForm rfidForm = new ErpRfidForm();
            rfidForm.setId(stockIn.getId());
            rfidForm.setSkuStockId(0L);//不以skuStockId做条件
            warehouseProductList = erpWarehouseProductsService.selectListForStockInNew(rfidForm);
            updateStockInCompleteRfid(stockIn, listInventory, warehouseProductList, takeDeliveryRecordStatus);
        }

        if (stockIn.getInType() == StockInTypeEnum.PURCHASE.getCode()) {
            boolean isDeliveryCompleted = true;
            boolean isPurchaseCompleted = true;
            List<ErpStockInDetail> stockInDetailList = erpStockInDetailService.getStockInDetailByStockInId(stockIn.getId());
            List<ErpPurchaseOrderDetail> updatePurchaseOrderDetailList = new ArrayList<>();
            List<ErpPurchaseOrderDeliveryDetail> updatePurchaseOrderDeliveryDetail = new ArrayList<>();
            ErpPurchaseOrderDelivery purchaseDeliveryOrder;
            long purchaseDeliveryOrderId = Long.parseLong(stockIn.getDeliveryInBillNumber());

            LambdaQueryWrapper<ErpPurchaseOrderDelivery> lqw1 = new LambdaQueryWrapper<>();
            lqw1.eq(ErpPurchaseOrderDelivery::getId, purchaseDeliveryOrderId);
            purchaseDeliveryOrder = erpPurchaseOrderDeliveryService.getOne(lqw1);

            LambdaQueryWrapper<ErpPurchaseOrderDeliveryDetail> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ErpPurchaseOrderDeliveryDetail::getPurchaseOrderDeliveryId, purchaseDeliveryOrderId);
            List<ErpPurchaseOrderDeliveryDetail> purchaseDeliveryOrderDetails = erpPurchaseOrderDeliveryDetailService.list(lqw);

            ErpPurchaseOrder purchaseOrder = erpPurchaseOrderService.getById(purchaseDeliveryOrder.getPurchaseOrderId());
            if (purchaseOrder == null) {
                throw new RuntimeException("该采购单：" + purchaseDeliveryOrder.getPurchaseOrderId() + "不存在");
            }
            List<ErpPurchaseOrderDetail> purchaseOrderDetailList = erpPurchaseOrderDetailService.getPurchaseDetail(purchaseDeliveryOrder.getPurchaseOrderId());
            ErpPurchaseOrderDeliveryDetail purchaseOrderDeliveryDetailItem;
            ErpPurchaseOrderDetail purchaseOrderDetail;
            for (ErpStockInDetail stockInDetail : stockInDetailList) {
                purchaseOrderDeliveryDetailItem = null;
                for (ErpPurchaseOrderDeliveryDetail detail : purchaseDeliveryOrderDetails) {
                    if (Objects.equals(stockInDetail.getProductId(), detail.getProductId()) &&
                        Objects.equals(stockInDetail.getSkuStockId(), detail.getSkuStockId())) {
                        purchaseOrderDeliveryDetailItem = detail;
                        break;
                    }
                }
                if (purchaseOrderDeliveryDetailItem != null) {
                    purchaseOrderDeliveryDetailItem.setCompleteQty(purchaseOrderDeliveryDetailItem.getCompleteQty() + stockInDetail.getInNumber());
                    if (purchaseOrderDeliveryDetailItem.getCompleteQty() < purchaseOrderDeliveryDetailItem.getDeliveryQty()) {
                        isDeliveryCompleted = false;
                    }
                    updatePurchaseOrderDeliveryDetail.add(purchaseOrderDeliveryDetailItem);
                    purchaseOrderDetail = ErpStockInServiceImpl.getPurchaseOrderDetail(purchaseOrderDetailList, purchaseOrderDeliveryDetailItem);
                    if (purchaseOrderDetail != null) {
                        purchaseOrderDetail.setCompleteQuantity(purchaseOrderDetail.getCompleteQuantity() + stockInDetail.getInNumber());
                        if (purchaseOrderDetail.getCompleteQuantity() < purchaseOrderDetail.getPurchaseQuantity()) {
                            isPurchaseCompleted = false;
                        }
                        updatePurchaseOrderDetailList.add(purchaseOrderDetail);
                    }
                }
            }

            if (isPurchaseCompleted) {
                for (ErpPurchaseOrderDetail purchaseOrderDetailTemp : purchaseOrderDetailList) {
                    if (purchaseOrderDetailTemp.getCompleteQuantity() < purchaseOrderDetailTemp.getPurchaseQuantity()) {
                        isPurchaseCompleted = false;
                        break;
                    }
                }
            }
            if (isDeliveryCompleted) {
                for (ErpPurchaseOrderDeliveryDetail detail : purchaseDeliveryOrderDetails) {
                    if (detail.getCompleteQty() < detail.getDeliveryQty()) {
                        isDeliveryCompleted = false;
                        break;
                    }
                }
            }
            if (updatePurchaseOrderDetailList.size() > 0) {
                erpPurchaseOrderDetailService.updateBatchById(updatePurchaseOrderDetailList);
            }
            if (updatePurchaseOrderDeliveryDetail.size() > 0) {
                erpPurchaseOrderDeliveryDetailService.updateBatchById(updatePurchaseOrderDeliveryDetail);
            }
            if (isDeliveryCompleted) {
                purchaseDeliveryOrder.setStatus(ErpPurchaseOrderDeliveryEnum.COMPETED.getCode());
                erpPurchaseOrderDeliveryService.updateById(purchaseDeliveryOrder);
                if (isPurchaseCompleted) {
                    purchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.COMPETED.getCode());
                    purchaseOrder.setCompleteTime(new Date());
                    erpPurchaseOrderService.updateById(purchaseOrder);
                }
            }

        } else if (stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
            ErpB2bPurchaseOrder b2bPurchaseOrder = erpB2bPurchaseOrderService.getById(stockIn.getDeliveryInBillNumber());
            if(b2bPurchaseOrder != null){
                b2bPurchaseOrder.setStatus(ErpB2bPurchaseOrderStatusEnum.COMPETED.getCode());
                b2bPurchaseOrder.setCompleteTime(new Date());
                erpB2bPurchaseOrderService.updateById(b2bPurchaseOrder);
            }
            List<ErpStockInDetail> stockInDetailList = erpStockInDetailService.getStockInDetailByStockInId(stockIn.getId());
            for (ErpStockInDetail stockInDetail : stockInDetailList) {
                List<ErpInventory> erpInventoryList = erpInventoryService.getInventory(stockIn.getWarehouseId(), stockInDetail.getProductId(), stockInDetail.getSkuStockId());
                if (erpInventoryList != null && erpInventoryList.size() > 0) {
                    erpInventoryList.get(0).setPurchaseQuantity(erpInventoryList.get(0).getPurchaseQuantity() - stockInDetail.getInNumber());
                    erpInventoryService.updateById(erpInventoryList.get(0));
                }
            }
        }else if (stockIn.getInType() == StockInTypeEnum.DISASSEMBLE.getCode()) {
            //复合商品拆装进仓完成，更新复合商品拆装单为已完成
            ErpCompositeDisassemble compositeDisassemble = erpCompositeDisassembleService.getById(Long.valueOf(stockIn.getDeliveryInBillNumber()));
            if (compositeDisassemble != null) {
                compositeDisassemble.setStatus(ErpCompositeDisassembleStatusEnum.COMPLETED.getCode());
                erpCompositeDisassembleService.updateById(compositeDisassemble);
            }
        } else if (stockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()) {
            //更新自提进仓单明细

            List<ErpStockInDetail> stockInDetailList = erpStockInDetailService.getStockInDetailByStockInId(stockIn.getId());
            List<ErpTakeDeliveryItem> updateTakeDeliList = new ArrayList<>();
            Long pickupID = Long.valueOf(stockIn.getDeliveryInBillNumber());
            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(pickupID);
            List<ErpTakeDeliveryItem> shopTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(pickupID);
            List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(takeDeliveryRecord.getOrderId());
            List<ShopOrderItem> shopOrderItemUpdateList = new ArrayList<>();

            //按商品分组
            Map<String, Long> groupMap = new HashMap<>();
            for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
                long dliSku = (shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
                String key = ""+shopTakeDeliveryItem.getProductId()+dliSku;
                Long value = groupMap.get(key);
                if(value == null){
                    value = shopTakeDeliveryItem.getOutQty();
                }else {
                    value += shopTakeDeliveryItem.getOutQty();
                }
                groupMap.put(key, value);
            }
            for (ErpStockInDetail stockInDetail : stockInDetailList) {
                String detailModeKey = ""+stockInDetail.getProductId()+(stockInDetail.getSkuStockId() == null ? -1 : stockInDetail.getSkuStockId());
                long OutMaxQty = groupMap.get(detailModeKey);//每个商品已出仓数
                long canInQty = stockInDetail.getInNumber();//实际可入仓数
                for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
                    String key = ""+shopTakeDeliveryItem.getProductId()+(shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
                    if (detailModeKey.equals(key)) {
                        long inQty = 0;
                        if (stockInDetail.getInNumber() <= OutMaxQty) {
                            if(canInQty >0){//分配完的就不继续了
                                long itemOutQty = shopTakeDeliveryItem.getOutQty();
                                if(itemOutQty <= 0) continue;
                                if (canInQty >= itemOutQty) {
                                    inQty = itemOutQty;
                                    shopTakeDeliveryItem.setOutQty(0L);
                                    canInQty -= itemOutQty;
                                } else {
                                    inQty = canInQty;
                                    shopTakeDeliveryItem.setOutQty(shopTakeDeliveryItem.getOutQty()-canInQty);
                                    canInQty = 0;
                                }
                                updateTakeDeliList.add(shopTakeDeliveryItem);
                                ShopOrderItem shopOrderItem = TakeDeliveryTools.getShopOrderItem(shopOrderItemList, shopTakeDeliveryItem.getOrderItemId());
                                if (shopOrderItem == null) {
                                    throw new RuntimeException("对不起，系统错误！");
                                }
                                int cancelTakeQty = shopOrderItem.getProductDeliveryQty() - (int)inQty;
                                if (cancelTakeQty >= 0) {
                                    shopOrderItem.setProductDeliveryQty(cancelTakeQty);
                                    shopOrderItemUpdateList.add(shopOrderItem);
                                }
                            }
                        } else {
                            String strMsg = "系统错误，送货单的已出仓数量" + OutMaxQty + "小于本次进仓数量" + stockInDetail.getInNumber() + "！";
                            log.info(strMsg);
                            throw new Exception(strMsg);
                        }
                    }
                }
            }




            shopTakeDeliveryItemService.updateBatchById(updateTakeDeliList);
            if (shopOrderItemUpdateList.size() > 0) {
                shopOrderItemService.updateBatchById(shopOrderItemUpdateList);
            }
            takeDeliveryRecord.setStockOutStatus(InventoryOutStatusEnum.REFUND_OF_STOCK.getCode());
            shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
        }

    }

    /**
     * 进仓，更新库存数量和插入库存流水
     */
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    private List<ErpInventory> updateInventoryAndInsertHistory(ErpStockIn erpStockIn) throws Exception {
        boolean isChangeLockQty = false;
        List<ErpInventory> listInventory = new ArrayList<>();

        if (erpStockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()
                && erpStockInMapper.checkHaveOrderReturnApplyRecord(Long.parseLong(erpStockIn.getDeliveryInBillNumber())) == 0) {
            isChangeLockQty = true;
        }
        BigDecimal price;
        int lockQuantity;
        int stockQuantity;
        int productType;
        int returnStock;
        List<ErpStockInDetail> erpStockInDetailList = iErpStockInDetailService.getStockInDetailByStockInId(erpStockIn.getId());
        if (!erpStockInDetailList.isEmpty()) {
            for (ErpStockInDetail erpStockInDetail : erpStockInDetailList) {
                if (erpStockInDetail.getInNumber() == 0) {
                    continue;
                }
                ErpShopProduct shopProduct = productMapper.selectById(erpStockInDetail.getProductId());

                if (shopProduct.getDeleteStatus() == DeleteStatus.DELETED.getCode().intValue()) {
                    throw new Exception("此商品已被删除，请核对: " + shopProduct.getName());
                }
                productType = shopProduct.getProductType() == null ? 0 : shopProduct.getProductType();
                if (isChangeLockQty) {
                    lockQuantity = erpStockInDetail.getInNumber();
                    stockQuantity = 0;
                } else {
                    stockQuantity = erpStockInDetail.getInNumber();
                    lockQuantity = 0;
                }


                // 【其他进仓】不算【移动平均价】，原进货价不变      2022/3/14
                // 移动平均价（平均成本价）
                if (erpStockIn.getInType() != StockInTypeEnum.OTHER.getCode()) {
                    if (erpStockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
                        price = erpStockInDetail.getInCostPrice() != null ? erpStockInDetail.getInCostPrice() : BigDecimal.ZERO;
                    } else {
                        price = erpStockInDetail.getPrice() != null ? erpStockInDetail.getPrice() : BigDecimal.ZERO;
                    }
                    inventoryHandler.updateInventoryAndCalCost(erpStockIn.getWarehouseId(), erpStockIn.getWarehouseSubId(), erpStockInDetail.getProductId(),
                            erpStockInDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.STOCK_IN_FORM.getCode(), erpStockIn.getId(), "", shopProduct.getErpUnitId(),
                            productType, stockQuantity, lockQuantity, price);
                } else {
                    inventoryHandler.updateInventoryAndCreateHistory(erpStockIn.getWarehouseId(), erpStockIn.getWarehouseSubId(), erpStockInDetail.getProductId(),
                            erpStockInDetail.getSkuStockId(), ErpInventoryHistorySourceTypeEnum.STOCK_IN_FORM.getCode(), erpStockIn.getId(), "",
                            shopProduct.getErpUnitId(), productType, stockQuantity, lockQuantity, 0);
                }
                if ((erpStockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode() ||
                        erpStockIn.getInType() == StockInTypeEnum.RETURN.getCode() ||
                        erpStockIn.getInType() == StockInTypeEnum.OFFLINE_SALES_REFUND.getCode()) && productType == 1) {
                    //套装商品
                    List<ShopCombinModel> combinModelList = this.productMapper.setectCombinModelList(erpStockInDetail.getProductId());
                    if (combinModelList != null && combinModelList.size() > 0) {
                        for (ShopCombinModel combinModel : combinModelList) {
                            returnStock = erpStockInDetail.getInNumber() * combinModel.getProductCombinStock();
                            inventoryHandler.updateInventoryAndCreateHistory(erpStockIn.getWarehouseId(), erpStockIn.getWarehouseSubId(), combinModel.getProductCombinId(),
                                    combinModel.getProductCombinSkuId(), ErpInventoryHistorySourceTypeEnum.STOCK_IN_FORM.getCode(), erpStockIn.getId(), "",
                                    combinModel.getUintId(), ProductType.SINGPRODUCT.getCode(), 0, 0, returnStock);

                        }
                    }
                }
            }
        }

        log.info("stockIn complete success  : " + erpStockIn);
        if (erpStockIn.getInType() == StockInTypeEnum.RETURN.getCode() || erpStockIn.getInType() == StockInTypeEnum.OFFLINE_SALES_REFUND.getCode()) {//退货
            log.info("stockIn updateShopOrderReturnApplyStatus  : " + erpStockIn.getDeliveryInBillNumber());
            //将关联的退货单状态改为待退款
            erpStockInMapper.updateShopOrderReturnApplyStatus(erpStockIn.getDeliveryInBillNumber(), 6);
        } else if (erpStockIn.getInType() == StockInTypeEnum.SELF_WITHDRAWAL.getCode()) {
            //提货单的出仓标识改为未出仓
            log.info("stockIn updateShopTakeDeliveryStockOutStatus  : " + erpStockIn.getDeliveryInBillNumber());
            log.info("stockIn updateShopTakeDeliveryItemStockOutStatus  : " + erpStockIn.getDeliveryInBillNumber());
            stockOutMapper.updateShopTakeDeliveryStockOutStatus(Long.parseLong(erpStockIn.getDeliveryInBillNumber()), 0);
            stockOutMapper.updateShopTakeDeliveryItemStockOutStatus(Long.parseLong(erpStockIn.getDeliveryInBillNumber()), 0);
        }

        return listInventory;
    }


    /**
     * 进仓完成时，更新RFID记录
     */
    @DLock(key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE)
    private List<ErpWarehouseProducts> updateStockInCompleteRfid(ErpStockIn stockIn, List<ErpInventory> listInventory,
                                                                 List<ErpWarehouseProducts> warehouseProductList, Integer takeDeliveryRecordStatus) throws Exception {

        List<ErpStockInDetail> erpStockInDetailList = iErpStockInDetailService.getStockInDetailByStockInId(stockIn.getId());

        Integer productType; //是套装商品还是单品商品
        BigDecimal costPrice = null;
        BigDecimal inPrice = null;
        List<Long> warehouseProductIdList = new ArrayList<>(warehouseProductList.size());
        for (ErpWarehouseProducts erpWarehouseProducts : warehouseProductList) {
            Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "进仓(原)", RfidStatusLogOperateTypeEnum.STOCK_IN.getCode(), erpStockInDetailList.get(0).getStockInId().toString());

            if (erpWarehouseProducts.getProductType() != null) {
                productType = erpWarehouseProducts.getProductType();
            } else {
                productType = erpWarehouseProductsService.isProductSet(erpWarehouseProducts.getProductId());
            }

            if (StockInTypeEnum.SELF_WITHDRAWAL.getCode() == stockIn.getInType()) {
                if (takeDeliveryRecordStatus == 1) { // 已核销（没得退。暂无此情况 2021-11-17）
                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                } else { // 待核销/已取消
                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                }
            } else if (StockInTypeEnum.RETURN.getCode() == stockIn.getInType() || StockInTypeEnum.OFFLINE_SALES_REFUND.getCode() == stockIn.getInType()) {
                erpWarehouseProducts.setSalesTime(null);
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                if (erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.ACTIVITY.getCode().intValue() ||
                        erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.SECKILL.getCode().intValue()) {
                    erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());

                }
                warehouseProductIdList.add(erpWarehouseProducts.getId());
            } else {
                //如果是hi内部销售入仓的话就更新商品的updatetime  复合商品拆装
                if (StockInTypeEnum.INNER_SALE.getCode() == stockIn.getInType() ||
                        StockInTypeEnum.DISASSEMBLE.getCode() == stockIn.getInType()) {
                    rfidStatusLogService.updateShopProductTime(erpWarehouseProducts.getProductId(), stockIn.getCompleteTime());
                }
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
            }

            erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.PENDING.getCode());
            erpWarehouseProducts.setStockInId(stockIn.getId());
            erpWarehouseProducts.setWarehouseId(stockIn.getWarehouseId());
            erpWarehouseProducts.setWarehouseSubId(stockIn.getWarehouseSubId());
            erpWarehouseProducts.setStockInTime(stockIn.getCompleteTime());
            erpWarehouseProducts.setUpdateTime(stockIn.getCompleteTime());

            // 【其他进仓】不算【移动平均价】，原进货价不变      2022/3/14
            if (stockIn.getInType() != StockInTypeEnum.OTHER.getCode()) {
                COST_PRICE_LOOP:
                for (ErpInventory inv : listInventory) {
                    if (erpWarehouseProducts.getProductId().compareTo(inv.getProductId()) == 0
                            && ((erpWarehouseProducts.getSkuStockId() == null && inv.getSkuStockId() == null)
                            || (erpWarehouseProducts.getSkuStockId().compareTo(inv.getSkuStockId()) == 0))) {
                        costPrice = inv.getUnitCost();
                        break COST_PRICE_LOOP;
                    }
                }
                erpWarehouseProducts.setCostPrice(costPrice);

                IN_DETAIL_LOOP:
                for (ErpStockInDetail inDetail : erpStockInDetailList) {
                    if (erpWarehouseProducts.getProductId().compareTo(inDetail.getProductId()) == 0
                            && ((erpWarehouseProducts.getSkuStockId() == null && inDetail.getSkuStockId() == null)
                            || (erpWarehouseProducts.getSkuStockId().compareTo(inDetail.getSkuStockId()) == 0))) {
                        if (stockIn.getInType() == StockInTypeEnum.INNER_SALE.getCode()) {
                            inPrice = inDetail.getInCostPrice() != null ? inDetail.getInCostPrice() : BigDecimal.ZERO;
                        } else {
                            inPrice = inDetail.getPrice() != null ? inDetail.getPrice() : BigDecimal.ZERO;
                        }
                        break IN_DETAIL_LOOP;
                    }
                }
                erpWarehouseProducts.setInPrice(inPrice); // 进货价
            }

            log.info("update stockin RFID : " + erpWarehouseProducts);
            this.rfidStatusLogTools.save(erpWarehouseProducts, "进仓(新)", RfidStatusLogOperateTypeEnum.STOCK_IN.getCode(), erpStockInDetailList.get(0).getStockInId().toString(), logId);
            //更新销售时间为空
//            erpWarehouseProductsService.lambdaUpdate().eq(ErpWarehouseProducts::getId, erpWarehouseProducts.getId())
//                    .set(ErpWarehouseProducts::getSalesTime, null)
//                    .update();

            /*
             * 处理套装商品的单品RFID
             */
            if (ShopProductType.COMBINPRODUCT.getCode().intValue() == productType) {
                erpConstituteService.doStockInRfid(erpWarehouseProducts.getId(), stockIn.getInType());
            }
        }

        //统一更新rfid表
        erpWarehouseProductsService.updateBatchById(warehouseProductList);

        //统一更新退款进仓后 shop_order_warehouse_product表
        if (warehouseProductIdList.size() > 0) {
            List<ShopOrderWarehouseProducts> shopOrderWarehouseProductsList = shopOrderWarehouseProductsService.list(new LambdaQueryWrapper<ShopOrderWarehouseProducts>()
                    .eq(ShopOrderWarehouseProducts::getIsRefund, OrderWarehoustProductRefundTypeEnum.N.getCode())
                    .in(ShopOrderWarehouseProducts::getWarehouseProductsId, warehouseProductIdList));
            if (shopOrderWarehouseProductsList != null && shopOrderWarehouseProductsList.size() > 0) {
                shopOrderWarehouseProductsList.forEach(shopOrderWarehouseProducts -> {
                    shopOrderWarehouseProducts.setIsRefund(OrderWarehoustProductRefundTypeEnum.Y.getCode());
                });
                shopOrderWarehouseProductsService.updateBatchById(shopOrderWarehouseProductsList);
            }
        }
        return warehouseProductList;
    }

}




