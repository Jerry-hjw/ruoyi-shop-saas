package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockOutQueryForm;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.erp.mapper.ErpSubInventoryMapper;
import com.ruoyi.model.DeliveryModel;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.model.StockOutModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.domain.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service("erpTakeSelfStockOutService")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpTakeSelfStockOutImpl extends ServiceImpl<ErpStockOutMapper, ErpStockOut> implements IErpStockOutService {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ErpStockOutMapper erpStockOutMapper;
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final ErpSubInventoryMapper subInventoryMapper;
    private final IErpStockOutDetailService erpStockOutDetailService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final IErpStockInService erpStockInService;

    @Override
    public List<StockOutModel> selectStockOutByPage(StockOutModel queryModel) {
        return erpStockOutMapper.selectStockOut(queryModel);
    }

    @Override
    public StockOutModel getStockOutById(Long stockOutId) {
        StockOutModel stockOut = null;
        StockOutModel queryModel = new StockOutModel();
        queryModel.setId(stockOutId);
        List<StockOutModel> list = erpStockOutMapper.selectStockOut(queryModel);

        if (list != null && list.size() > 0) {
            stockOut = list.get(0);
            stockOut.setStockOutDetailList(erpStockOutDetailMapper.getOvStockOutDetailByStockOutId(stockOutId));
        }

        return stockOut;
    }

    @Override
    public ErpStockOut createStockOut(StockOutModel stockOutModel) throws Exception {
        ErpStockOut stockOut = new ErpStockOut();
        BeanUtils.copyProperties(stockOutModel, stockOut);

        if (stockOutModel.getStockOutType() != StockOutTypeEnum.SELF_PICKUP.getCode()) {
            throw new Exception("出仓单的类型必须是自提。");
        }
        if (StringUtils.isBlank(stockOutModel.getDeliveryOutBillNumber())) {//自提
            throw new Exception("自提单单号为空信息。");
        }
        long pickupID = Long.parseLong(stockOutModel.getDeliveryOutBillNumber());
        checkTakeDelivery(pickupID);
        List<StockOutDetailModel> stockOutDetailModelList;
        List<ErpStockOutDetail> erpStockOutDetailList = new ArrayList<>();
        List<ErpTakeDeliveryItem> shopTakeDeliveryItemList;
        shopTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(pickupID);

        if (StringUtils.isNotBlank(stockOutModel.getDetailListJson())) {
            ErpStockOutDetail detail;
            boolean isInput = false;
            stockOutDetailModelList = JSON.parseObject(stockOutModel.getDetailListJson(), new TypeReference<List<StockOutDetailModel>>() {
            });
            for (StockOutDetailModel detailModel : stockOutDetailModelList) {
                if (detailModel.getOutQty() > 0) {
                    if (CheckDetailItem(detailModel, shopTakeDeliveryItemList)) {
                        detail = new ErpStockOutDetail();
                        BeanUtils.copyProperties(detailModel, detail);
                        erpStockOutDetailList.add(detail);
                        isInput = true;
                    } else {
                        throw new Exception("商品:" + detailModel.getProductId() + " 出仓数量不能大于自提单可出仓数量。");
                    }
                }
            }
            if (!isInput) {
                throw new Exception("至少有一个商品的出仓数量大于0。");
            }
        }

        stockOut.setCreateTime(new Date());
        this.save(stockOut);
        for (ErpStockOutDetail erpStockOutDetail : erpStockOutDetailList) {
            erpStockOutDetail.setStockOutId(stockOut.getId());
        }
        erpStockOutDetailService.saveBatch(erpStockOutDetailList);
        return stockOut;
    }

    private void checkTakeDelivery(Long pickupID) throws Exception {

        ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(pickupID);
        if (takeDeliveryRecord == null) {
            throw new Exception("自提单单号无效。");
        }

        if (!takeDeliveryRecord.getStatus().equals(TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode())) {
            throw new Exception("自提单状态不是待提货。");
        }

        if (takeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.OUT_OF_STOCK.getCode())) {
            throw new Exception("自提单已完成出仓。");
        }
    }

    private boolean CheckDetailItem(StockOutDetailModel detailModel, List<ErpTakeDeliveryItem> shopTakeDeliveryItemList) {
        Map<String, Integer> groupMap = new HashMap<>();
        for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
            long dliSku = (shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
            String key = ""+shopTakeDeliveryItem.getProductId()+dliSku;
            Integer value = groupMap.get(key);
            if(value == null){
                value = shopTakeDeliveryItem.getTakeCount();
            }else {
                value += shopTakeDeliveryItem.getTakeCount();
            }
            groupMap.put(key, value);
        }
        String detailModeKey = ""+detailModel.getProductId()+(detailModel.getSkuStockId() == null ? -1 : detailModel.getSkuStockId());
        Integer takeCount = groupMap.get(detailModeKey);
        if (takeCount != null) {
            return detailModel.getOutQty() <= takeCount;
        }
        return false;
    }

    @Override
    public void editExpress(StockOutModel stockOutModel) {

    }

    @Override
    public void updateStockOut(StockOutModel stockOutModel) throws Exception {
        ErpStockOutDetail detail;
        List<ErpTakeDeliveryItem> shopTakeDeliveryItemList;
        ErpStockOut stockOut = erpStockOutMapper.selectById(stockOutModel.getId());
        if (stockOut == null) {
            throw new Exception("找不到对应的出仓单信息。");
        }
        if (stockOut.getStatus() != StockOutStatusEnum.CAREATED.getCode()) {
            throw new Exception("出仓单的状态不正确。");
        }
        long pickupID = Long.parseLong(stockOutModel.getDeliveryOutBillNumber());
        checkTakeDelivery(pickupID);
        List<StockOutDetailModel> stockOutDetailNewList = JSON.parseObject(stockOutModel.getDetailListJson(), new TypeReference<List<StockOutDetailModel>>() {
        });

        stockOut.setRemark(stockOutModel.getRemark());
        stockOut.setOtherFile(stockOutModel.getOtherFile());
        this.updateById(stockOut);

        List<StockOutDetailModel> erpStockOutDetail = this.erpStockOutDetailService.getStockOutDetailByStockOutId(stockOutModel.getId());
        shopTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(pickupID);
        boolean isInput = false;
        for (StockOutDetailModel detailModel : stockOutDetailNewList) {
            if (detailModel.getOutQty() > 0) {
                if (CheckDetailItem(detailModel, shopTakeDeliveryItemList)) {
                    isInput = true;
                } else {
                    throw new Exception("商品:" + detailModel.getProductId() + " 出仓数量不能大于自提单可出仓数量。");
                }
            }
        }
        if (!isInput) {
            throw new Exception("至少有一个商品的出仓数量大于0。");
        }
        for (StockOutDetailModel detailModel : stockOutDetailNewList) {
            if (CheckDetailItem(detailModel, shopTakeDeliveryItemList)) {
                long sku = (detailModel.getSkuStockId() == null ? -1 : detailModel.getSkuStockId());
                detail = getStockOutDtl(erpStockOutDetail, detailModel.getProductId(), sku);
                if (detail == null) {
                    detail = new ErpStockOutDetail();
                    detail.setProductId(detailModel.getProductId());
                    detail.setSkuStockId(detailModel.getSkuStockId());
                    detail.setUnitId(detailModel.getUnitId());
                    detail.setStockOutId(stockOut.getId());
                    detail.setOutQty(detailModel.getOutQty());
                    erpStockOutDetailService.save(detail);
                } else {
                    detail.setOutQty(detailModel.getOutQty());
                    erpStockOutDetailService.updateById(detail);
                }
            } else {
                throw new Exception("商品:" + detailModel.getProductId() + " 出仓数量不能小于自提单可出仓数量。");
            }
        }
        DeleteStockOutDtl(erpStockOutDetail, stockOutDetailNewList);
    }

    private void DeleteStockOutDtl(List<StockOutDetailModel> erpStockOutDetail, List<StockOutDetailModel> StockOutNewDetail) {
        boolean isFind;
        for (StockOutDetailModel stockOutDetailModel : erpStockOutDetail) {
            isFind = false;
            for (StockOutDetailModel outDetailModel : StockOutNewDetail) {
                long outSku = (stockOutDetailModel.getSkuStockId() == null ? -1 : stockOutDetailModel.getSkuStockId());
                long NewSku = (outDetailModel.getSkuStockId() == null ? -1 : outDetailModel.getSkuStockId());
                if (stockOutDetailModel.getProductId().equals(outDetailModel.getProductId()) && outSku == NewSku) {
                    isFind = true;
                    break;
                }
            }
            if (!isFind) {
                erpStockOutDetailService.removeById(stockOutDetailModel.getId());
            }

        }
    }

    private ErpStockOutDetail getStockOutDtl(List<StockOutDetailModel> erpStockOutDetail, long ProductId, long SkuStockId) {
        StockOutDetailModel oResult = null;
        for (StockOutDetailModel stockOutDetailModel : erpStockOutDetail) {
            long outSku = (stockOutDetailModel.getSkuStockId() == null ? -1 : stockOutDetailModel.getSkuStockId());
            if (stockOutDetailModel.getProductId() == ProductId && outSku == SkuStockId) {
                oResult = stockOutDetailModel;
            }
        }
        return oResult;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveStockOut(StockOutModel stockOutModel, Integer salePointType) throws Exception {
        String strMsg;
        logger.info("begin to approve stockOut :" + stockOutModel.getId());

        ErpStockOut stockOut = erpStockOutMapper.selectById(stockOutModel.getId());

        if (stockOut == null) {
            strMsg = "找不到编号为" + stockOutModel.getId() + "的出仓单！";
            logger.info(strMsg);
            throw new Exception(strMsg);
        }

        if (!stockOut.getStatus().equals(ErpStockOutStatusEnum.CREATED.getCode())) {// 非待审批
            strMsg = "编号为" + stockOut.getId() + "的出仓单不是待审批状态！";
            logger.info(strMsg);
            throw new Exception(strMsg);
        }
        long pickupID = Long.parseLong(stockOut.getDeliveryOutBillNumber());
        checkTakeDelivery(pickupID);

        List<StockOutDetailModel> detailList = this.erpStockOutDetailService.getStockOutDetailByStockOutId(stockOut.getId());
        if (CollectionUtils.isEmpty(detailList)) {
            strMsg = "编号为" + stockOut.getId() + "的出仓单没有明细记录！";
            logger.info(strMsg);
            throw new Exception(strMsg);
        }

        /*
         * 检查库存是否能满足出仓
         */
        ErpSubInventory subInventory;
        for (ErpStockOutDetail stockOutDetail : detailList) {
            if (stockOutDetail.getOutQty() > 0) {
                logger.info(" check inventory detail : " + stockOut.getWarehouseId() + "   " + stockOutDetail.getProductId());

                subInventory = getSubInventory(stockOut.getWarehouseId(), stockOut.getWarehouseSubId(), stockOutDetail.getProductId(), stockOutDetail.getSkuStockId());
                if (subInventory == null) {
                    throw new Exception("编号为" + stockOutDetail.getProductId() + "商品找不对应的库存记录！");
                }

                if (subInventory.getLockQuantity() + subInventory.getStockQuantity() < stockOutDetail.getOutQty()) {
                    throw new Exception("编号为" + stockOutDetail.getProductId() + "商品的出仓数量超过冻结库存！");
                }
            }
        }

        logger.info("approve stockOut begin to update data :" + stockOutModel.getId());

        Date now = new Date();

        stockOut.setApprover(stockOutModel.getApprover());
        stockOut.setApproveTime(now);
        if (stockOutModel.getStatus().equals(ErpStockOutStatusEnum.REFUSE.getCode())) {// 已拒绝
            stockOut.setRejectReason(stockOutModel.getRejectReason());
            stockOut.setStatus(ErpStockOutStatusEnum.REFUSE.getCode());
            erpStockOutMapper.updateById(stockOut);
        } else if (stockOutModel.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())) {// 审批通过
            stockOut.setStatus(ErpStockOutStatusEnum.APPROVED.getCode());
            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(pickupID);
            List<ErpTakeDeliveryItem> shopTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(pickupID);
            //线下自提出仓，要更新提货单的已出仓数和提货单状态
            boolean isFinishOutStock = true;
            //按商品分组
            Map<String, Long> groupMap = new HashMap<>();
            for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
                long dliSku = (shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
                String key = ""+shopTakeDeliveryItem.getProductId()+dliSku;
                Long value = groupMap.get(key);
                if(value == null){
                    value = shopTakeDeliveryItem.getTakeCount() - shopTakeDeliveryItem.getOutQty();
                }else {
                    value += shopTakeDeliveryItem.getTakeCount() - shopTakeDeliveryItem.getOutQty();
                }
                groupMap.put(key, value);
            }
            for (ErpStockOutDetail detail : detailList) {
                if (detail.getOutQty() > 0) {
                    UpdateDeliveryDetailItem(detail, groupMap, shopTakeDeliveryItemList);
                } else {
                    erpStockOutDetailService.removeById(detail.getId());
                }
            }
            for (ErpTakeDeliveryItem erpTakeDeliveryItem : shopTakeDeliveryItemList) {
                if (erpTakeDeliveryItem.getOutQty() < erpTakeDeliveryItem.getTakeCount()) {
                    isFinishOutStock = false;
                    break;
                }
            }

            if (isFinishOutStock) {
                takeDeliveryRecord.setStockOutStatus(InventoryOutStatusEnum.OUT_OF_STOCK.getCode());
                shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
            } else {
                if (takeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode())) {
                    takeDeliveryRecord.setStockOutStatus(InventoryOutStatusEnum.OUTING_OF_STOCK.getCode());
                    shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
                }
            }
            erpStockOutMapper.updateById(stockOut);
        }
        logger.info("udpate stockOut status complete :" + stockOutModel.getId());
    }

    private void UpdateDeliveryDetailItem(ErpStockOutDetail detailModel, Map<String, Long> groupMap, List<ErpTakeDeliveryItem> shopTakeDeliveryItemList) throws Exception {
        String detailModeKey = ""+detailModel.getProductId()+(detailModel.getSkuStockId() == null ? -1 : detailModel.getSkuStockId());
        long outMaxQty = groupMap.get(detailModeKey);//每个商品最大可出仓数
        long canOutQty = detailModel.getOutQty();//实际可出仓数
        for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
            String key = ""+shopTakeDeliveryItem.getProductId()+(shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
            if (detailModeKey.equals(key)) {
                if (detailModel.getOutQty() <= outMaxQty) {
                    if(canOutQty > 0) {//分配完的就不继续了
                        long itemOutMaxQty = shopTakeDeliveryItem.getTakeCount() - shopTakeDeliveryItem.getOutQty();
                        if(itemOutMaxQty <= 0) continue;
                        if (canOutQty >= itemOutMaxQty) {
                            shopTakeDeliveryItem.setOutQty(shopTakeDeliveryItem.getOutQty() + itemOutMaxQty);
                            canOutQty -= itemOutMaxQty;
                        } else {
                            shopTakeDeliveryItem.setOutQty(shopTakeDeliveryItem.getOutQty() + canOutQty);
                            canOutQty = 0;
                        }
                        shopTakeDeliveryItemService.updateById(shopTakeDeliveryItem);
                    }
                } else {
                    String strMsg = "商品：“" + detailModel.getId() + "本次出仓数量" + detailModel.getOutQty() + "大于可送货数量" + outMaxQty + "！";
                    logger.info(strMsg);
                    throw new Exception(strMsg);
                }
            }
        }
    }

    @Override
    public boolean deleteStockOut(List<Long> ids) throws Exception {
        if (CollectionUtils.isEmpty(ids)) {
            throw new Exception("出仓单单号为空.");
        }

        Map<String, Object> deleteParamMap = new HashMap<>();
        int deleteResult = 0;
        for (Long id : ids) {
            ErpStockOut stockOut = erpStockOutMapper.selectById(id);
            if (stockOut == null) {
                throw new Exception("找不到对应的出仓单信息。");
            }
            if (stockOut.getStatus() != StockOutStatusEnum.CAREATED.getCode()) {
                throw new Exception("出仓单的状态不正确。");
            }
            deleteParamMap.clear();
            deleteParamMap.put("stock_out_id", id);
            erpStockOutDetailService.deleteByStockInId(id);
            erpStockOutDetailMapper.deleteByMap(deleteParamMap);
            deleteResult = erpStockOutMapper.deleteById(id);
        }
        return deleteResult > 0;

    }

    @Override
    public TableDataInfo selectListForPos(ErpStockOutQueryForm queryForm) {
        if (queryForm.getPageSize() != null && queryForm.getCurrentPage() != null) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        } else {
            PageHelper.startPage(0, 10);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<StockOutModel> list = erpStockOutMapper.selectStockOutForPos(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm) {
        return erpWarehouseProductsService.selectListForStockOut(rfidForm);
    }


    @Override
    public StockOutModel getDetail(Long id) {
        StockOutModel stockOutModel = new StockOutModel();
        List<StockOutDetailModel> stockOutDetailModelList = erpStockOutDetailMapper.getDetail(id);
        stockOutModel.setOrderDeliveryId(id);
        stockOutModel.setStockOutDetailList(stockOutDetailModelList);
        return stockOutModel;
    }

    @Override
    public List<ErpStockOut> getListByDeliveryOutBillNumber(String deliveryOutBillNumber, Integer status) {
        LambdaQueryWrapper<ErpStockOut> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpStockOut::getDeliveryOutBillNumber, deliveryOutBillNumber);
        queryWrapper.eq(ErpStockOut::getStockOutType, StockOutTypeEnum.SELF_PICKUP.getCode());
        if (status != null) {
            queryWrapper.eq(ErpStockOut::getStatus, status);
        }
        return this.list(queryWrapper);
    }

    @Override
    public List<ErpStockOut> getBytakeOrderId(Long orderId, Integer status) {
        return erpStockOutMapper.getBytakeOrderId(orderId, status);
    }

    @Override
    public Map<String, Object> getReportMap(Long id) {
        return null;
    }

    @Override
    public boolean cancelStockOut(Long stockOutId) throws Exception {
        ErpStockOut stockOut = this.getById(stockOutId);
        if (stockOut == null) {
            throw new RuntimeException("该出仓单不存在");
        }
        if (StockOutStatusEnum.APPROVED.getCode() != stockOut.getStatus()) {
            throw new RuntimeException("该出仓单不处于已审核状态，不能取消");
        }

        List<StockOutDetailModel> stockOutDetailList = erpStockOutDetailMapper.getStockOutDetailByStockOutId(stockOutId);
        ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(stockOut.getDeliveryOutBillNumber());
        List<ErpTakeDeliveryItem> shopTakeDeliveryItemList = shopTakeDeliveryItemService.getListByPickUpId(takeDeliveryRecord.getId());
        boolean isClearing = true;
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
        for (StockOutDetailModel detail : stockOutDetailList) {
            if (!cancelDeliveryDetailItem(detail, groupMap, shopTakeDeliveryItemList)) {
                isClearing = false;
            }
        }
        if (isClearing) {
            takeDeliveryRecord.setStockOutStatus(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode());
        } else {
            takeDeliveryRecord.setStockOutStatus(InventoryOutStatusEnum.OUTING_OF_STOCK.getCode());
        }
        shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
        stockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
        return this.updateById(stockOut);
    }

    private boolean cancelDeliveryDetailItem(ErpStockOutDetail detailModel, Map<String, Long> groupMap, List<ErpTakeDeliveryItem> shopTakeDeliveryItemList) throws Exception {
        boolean isClearing = false;
        String detailModeKey = ""+detailModel.getProductId()+(detailModel.getSkuStockId() == null ? -1 : detailModel.getSkuStockId());
        long outMaxQty = groupMap.get(detailModeKey);//每个商品最大已出仓数
        long cancelOutQty = detailModel.getOutQty();//实际取消可出仓数
        for (ErpTakeDeliveryItem shopTakeDeliveryItem : shopTakeDeliveryItemList) {
            String key = ""+shopTakeDeliveryItem.getProductId()+(shopTakeDeliveryItem.getProductSkuId() == null ? -1 : shopTakeDeliveryItem.getProductSkuId());
            if (detailModeKey.equals(key)) {
                if (detailModel.getOutQty() <= outMaxQty) {
                    if(cancelOutQty > 0) {//分配完的就不继续了
                        long itemOutQty = shopTakeDeliveryItem.getOutQty();
                        if(itemOutQty <= 0) continue;
                        if (cancelOutQty >= itemOutQty) {
                            shopTakeDeliveryItem.setOutQty(0L);
                            cancelOutQty -= itemOutQty;
                        } else {
                            shopTakeDeliveryItem.setOutQty(itemOutQty-cancelOutQty);
                            cancelOutQty = 0;
                        }
                        shopTakeDeliveryItemService.updateById(shopTakeDeliveryItem);
                    }
                } else {
                    String strMsg = "系统错误，送货单的已出仓数量" + outMaxQty + "小于本次送货数量" + detailModel.getOutQty() + "！";
                    logger.info(strMsg);
                    throw new Exception(strMsg);
                }
                break;
            }
        }
        return isClearing;
    }

    @Override
    public boolean cancelStockOutByOrderId(Long orderId) {
        return baseMapper.cancelStockOutByOrderId(orderId);
    }

    @Override
    public DeliveryModel getDetailById(Long id) {
        return null;
    }


    private ErpSubInventory getSubInventory(Long warehouseId, Long warehouseSubId, Long ProductId, Long skuStockId) {
        LambdaQueryWrapper<ErpSubInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpSubInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpSubInventory::getWarehouseSubId, warehouseSubId);
        lqw.eq(ErpSubInventory::getProductId, ProductId);
        if (skuStockId == null) {
            lqw.isNull(ErpSubInventory::getSkuStockId);
        } else {
            lqw.eq(ErpSubInventory::getSkuStockId, skuStockId);
        }

        return subInventoryMapper.selectOne(lqw);
    }

    @Override
    public int getShopTakeDeilveryStatus(Long takeDeliveryId) {
        return baseMapper.getShopTakeDeilveryStatus(takeDeliveryId);
    }

    @Override
    public int updateShopOrderDeliverStatus(Long orderDeliveryId, Integer status, Date operatingTime) {
        return baseMapper.updateShopOrderDeliverStatus(orderDeliveryId, status, operatingTime);
    }

    @Override
    public int updateShopOrderStatusWarehouseSubId(String orderSn, Integer status, Long warehouseSubId) {
        return baseMapper.updateShopOrderStatusWarehouseSubId(orderSn, status, warehouseSubId);
    }

    @Override
    public List<Long> checkOrderDeliveryIsAllOut(Long orderDeliveryId) {
        return baseMapper.checkOrderDeliveryIsAllOut(orderDeliveryId);
    }

}
