package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.sms.SendSmsUtils;
import com.ruoyi.erp.common.enums.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.form.AreaAndPhone;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.erp.form.ErpStockOutQueryForm;
import com.ruoyi.erp.form.SmsMessageLogistics;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.erp.mapper.ErpStockOutMapper;
import com.ruoyi.erp.mapper.ErpSubInventoryMapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.*;
import com.ruoyi.model.domain.*;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.*;

/**
 * 出仓单Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-12
 */
@Service("erpStockOutService")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockOutServiceImpl extends ServiceImpl<ErpStockOutMapper, ErpStockOut> implements IErpStockOutService {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ErpStockOutMapper erpStockOutMapper;
    private final ErpStockOutDetailMapper erpStockOutDetailMapper;
    private final ErpSubInventoryMapper subInventoryMapper;
    private final IErpWarehouseProductsService erpWarehouseProductsService;
    private final IErpStockInService erpStockInService;
    private final IErpWarehouseService warehouseSevice;
    private final ISysUserService sysUserService;
    private final IErpStockOutDetailService iErpStockOutDetailService;
    private final ISysConfigService sysConfigService;
    private final IErpWarehouseSubService erpWarehouseSubService;

    @Override
    public synchronized void approveStockOut(StockOutModel stockOutModel, Integer salePointType) throws Exception {

        logger.info("begin to approve stockOut :" + stockOutModel.getId());

        ErpStockOut stockOut = erpStockOutMapper.selectById(stockOutModel.getId());

        if (stockOut == null) {
            logger.info("找不到编号为" + stockOutModel.getId() + "的出仓单！");
            throw new Exception("找不到编号为" + stockOutModel.getId() + "的出仓单！");
        }

        if (!stockOut.getStatus().equals(ErpStockOutStatusEnum.CREATED.getCode())) {// 非待审批
            logger.info("编号为" + stockOut.getId() + "的出仓单不是待审批状态！");
            throw new Exception("编号为" + stockOut.getId() + "的出仓单不是待审批状态！");
        }
        List<ShopOrderDeliveryItemModel> deliveryItemList = null;
        //按商品分组
        Map<String, Integer> groupMap = new HashMap<>();
        if (stockOut.getStockOutType() == StockOutTypeEnum.SALE.getCode()
                && stockOutModel.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())
                && stockOut.getOrderDeliveryId() != null) {//销售类型
            int orderDeliveryStatus = erpStockOutMapper.getShopOrderDeilveryStatus(stockOut.getOrderDeliveryId());
            if (orderDeliveryStatus != DeliveryEnums.PAYMENTED.getCode()) {//DeliveryEnums.PAYMENTED(7,"待发货"),
                logger.info("关联的发货单" + stockOut.getOrderDeliveryId() + "状态不是待审批状态！");
                //发货单不是待发货状态
                throw new Exception("关联的发货单" + stockOut.getOrderDeliveryId() + "状态不是待审批状态！");
            }

            deliveryItemList = erpStockOutMapper.getOrderDeliveryItemByOrderDeliveryId(stockOut.getOrderDeliveryId());
            if (deliveryItemList != null && !deliveryItemList.isEmpty()) {
                for (ShopOrderDeliveryItemModel deliveryItemModel : deliveryItemList) {
                    String key = "" + deliveryItemModel.getProductId() + (deliveryItemModel.getProductSkuId() == null ? -1 : deliveryItemModel.getProductSkuId());
                    Integer value = groupMap.get(key);
                    if (value == null) {
                        value = deliveryItemModel.getToOutQty();
                    } else {
                        value += deliveryItemModel.getToOutQty();
                    }
                    groupMap.put(key, value);
                }
            }

        } else if (stockOut.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()
                && stockOutModel.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())
                && StringUtils.isNotBlank(stockOut.getDeliveryOutBillNumber())) {
            //自提
            int takeDeilveryStatus = erpStockOutMapper.getShopTakeDeilveryStatus(Long.parseLong(stockOut.getDeliveryOutBillNumber()));
            if (takeDeilveryStatus != 0) {
                logger.info("关联的提货单" + stockOut.getDeliveryOutBillNumber() + "不是待取货状态，请核对提货单！");
                //发货单不是待发货状态
                throw new Exception("关联的提货单" + stockOut.getDeliveryOutBillNumber() + "不是待取货状态，请核对提货单！");
            }
        }

        Map<String, Object> queryDetailMap = new HashMap<>();
        queryDetailMap.put("stock_out_id", stockOut.getId());
        List<ErpStockOutDetail> detailList = erpStockOutDetailMapper.selectByMap(queryDetailMap);

        if (CollectionUtils.isEmpty(detailList)) {
            logger.info("编号为" + stockOut.getId() + "的出仓单没有明细记录！");
            throw new Exception("编号为" + stockOut.getId() + "的出仓单没有明细记录！");
        }


        ErpSubInventory inventory;

        if (stockOutModel.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())) {
            /*
             * 检查库存是否能满足出仓
             */
            for (ErpStockOutDetail detail : detailList) {
                if (detail.getOutQty() > 0) {
                    logger.info(" check inventory detail : " + stockOut.getWarehouseId() + "   " + detail.getProductId());

                    inventory = getSubInventory(stockOut.getWarehouseId(), stockOut.getWarehouseSubId(), detail.getProductId(), detail.getSkuStockId());
                    if (inventory == null) {
                        throw new Exception("编号为" + detail.getProductId() + "商品找不对应的库存记录！");
                    }
                    if (stockOut.getStockOutType().equals(StockOutTypeEnum.SALE.getCode())) {
                        // 销售出仓， 检查出仓数量有没有超过送货单中的商品总数量
                        String key = "" + detail.getProductId() + (detail.getSkuStockId() == null ? -1 : detail.getSkuStockId());
                        Integer value = groupMap.get(key);
                        if(detail.getOutQty() > value) {
                            throw new Exception("编号为" + detail.getProductId() + "商品本次出仓数量为 " + detail.getOutQty() + ", 当前待出仓数量为 " + value + "， 出仓数量超过待出仓数量，不能出仓！");
                        }

                        if ((inventory.getLockQuantity() + inventory.getStockQuantity()) < detail.getOutQty()) {
                            throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过可用库存加上冻结库存的总数量！");
                        }

                    } else if (stockOut.getStockOutType().equals(StockOutTypeEnum.SELF_PICKUP.getCode())
                            || stockOut.getStockOutType().equals(StockOutTypeEnum.INNER_SALES.getCode())) {
                        if (inventory.getLockQuantity() < detail.getOutQty()) {
                            throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过冻结库存！");
                        }
                    } else if (stockOut.getStockOutType().equals(StockOutTypeEnum.OFFLINE_SALES.getCode())) {
                        //线下销售分两种，直营看冻结，加盟看可用
                        if (salePointType != null && salePointType.equals(2)) {
                            if (inventory.getStockQuantity() < detail.getOutQty()) {
                                throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过待销售库存！");
                            }
                        } else {
                            if (inventory.getLockQuantity() < detail.getOutQty()) {
                                throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过冻结库存！");
                            }
                        }
                    } else {
                        if (inventory.getStockQuantity() < detail.getOutQty()) {
                            throw new Exception("编号为" + detail.getProductId() + "商品的出仓数量超过库存数量！");
                        }
                    }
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
            return;
        } else if (stockOutModel.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())) {// 审批通过
            stockOut.setStatus(ErpStockOutStatusEnum.APPROVED.getCode());
            erpStockOutMapper.updateById(stockOut);

            //销售出仓，要更新送货单的已出仓数和待出仓数（update shop_order_delivery_item）
            if (StockOutTypeEnum.SALE.getCode() == stockOut.getStockOutType()) {
                if(deliveryItemList != null) {
                    for (ErpStockOutDetail detail : detailList) {
                        String detailModeKey = "" + detail.getProductId() + (detail.getSkuStockId() == null ? -1 : detail.getSkuStockId());
                        Integer canOutQty = detail.getOutQty();//实际可出仓数
                        for (ShopOrderDeliveryItemModel deliveryItemModel : deliveryItemList) {
                            String key = "" + deliveryItemModel.getProductId() + (deliveryItemModel.getProductSkuId() == null ? -1 : deliveryItemModel.getProductSkuId());
                            if (detailModeKey.equals(key)) {
                                if (canOutQty > 0) {//分配完的就不继续了
                                    Integer itemModelToOutQty = deliveryItemModel.getToOutQty();
                                    if (itemModelToOutQty <= 0) continue;
                                    if (canOutQty >= itemModelToOutQty) {
                                        deliveryItemModel.setToOutQty(0);
                                        deliveryItemModel.setOutQty(deliveryItemModel.getOutQty()+itemModelToOutQty);
                                        canOutQty -= itemModelToOutQty;
                                    } else {
                                        deliveryItemModel.setToOutQty(deliveryItemModel.getToOutQty()-canOutQty);
                                        deliveryItemModel.setOutQty(deliveryItemModel.getOutQty()+canOutQty);
                                        canOutQty = 0;
                                    }
                                    erpStockOutMapper.updateShopOrderDeliveryItem(deliveryItemModel.getId(),
                                            deliveryItemModel.getToOutQty(), deliveryItemModel.getOutQty());
                                }
                            }
                        }
                    }
                }
            }
        }


        logger.info("udpate stockOut status complete :" + stockOutModel.getId());

    }
//
//	private ErpInventory getInventory(Long warehouseId, Long ProductId, Long skuStockId) {
//		LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<ErpInventory>();
//		lqw.eq(ErpInventory::getWarehouseId, warehouseId);
//		lqw.eq(ErpInventory::getProductId, ProductId);
//		if (skuStockId == null) {
//			lqw.isNull(ErpInventory::getSkuStockId);
//		} else {
//			lqw.eq(ErpInventory::getSkuStockId, skuStockId);
//		}
//
//		return inventoryMapper.selectOne(lqw);
//	}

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
    public List<StockOutModel> selectStockOutByPage(StockOutModel queryModel) {
        return erpStockOutMapper.selectStockOut(queryModel);
    }

    @Override
    public StockOutModel getStockOutById(Long stockOutId) {
        StockOutModel queryModel = new StockOutModel();
        queryModel.setId(stockOutId);
        List<StockOutModel> list = erpStockOutMapper.selectStockOut(queryModel);

        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        StockOutModel stockOut = list.get(0);

        stockOut.setStockOutDetailList(erpStockOutDetailMapper.getStockOutDetailByStockOutId(stockOutId));


//		if (stockOut.getOrderDeliveryId() != null) {
//			String wayBillNumber = erpStockOutMapper.getShopOrderDeliveryWayBillNumber(stockOut.getOrderDeliveryId());
//			if (StringUtils.isNotBlank(wayBillNumber)) {
//				JSONArray jsonArr = JSONArray.parseArray(wayBillNumber);
//				if (jsonArr.size() > 0) {
//					JSONObject jsonObj = jsonArr.getJSONObject(0);
//					stockOut.setExpressCompany(jsonObj.getLong("id"));
//					stockOut.setExpressNo(jsonObj.getString("deliverySn"));
//				}
//			}
//		}


        return stockOut;
    }

//	private List<ErpStockOutDetail> getStockDetailByStockOutId(Long stockOutId)throws Exception {
//		LambdaQueryWrapper<ErpStockOutDetail> queryWrapper = new LambdaQueryWrapper<>();
//		queryWrapper.eq(ErpStockOutDetail::getStockOutId, stockOutId);
//		queryWrapper.orderByDesc(ErpStockOutDetail::getId);
//		return erpStockOutDetailMapper.selectList(queryWrapper);
//	}

    @Override
    public ErpStockOut createStockOut(StockOutModel stockOutModel) throws Exception {
        ErpStockOut stockOut = new ErpStockOut();
        BeanUtils.copyProperties(stockOutModel, stockOut);

        if (stockOutModel.getStockOutType() == StockOutTypeEnum.SELF_PICKUP.getCode()
                && StringUtils.isNotBlank(stockOutModel.getDeliveryOutBillNumber())) {//自提
            Map<String, Object> queryMap = new HashMap<>();
            queryMap.put("delivery_out_bill_number", stockOutModel.getDeliveryOutBillNumber());
            List<ErpStockOut> tempList = erpStockOutMapper.selectByMap(queryMap);
            if (!CollectionUtils.isEmpty(tempList)) {
                for (ErpStockOut out : tempList) {
                    if (out.getStatus() == StockOutStatusEnum.CAREATED.getCode() || out.getStatus() == StockOutStatusEnum.APPROVED.getCode()) {
                        throw new RuntimeException("此提货单编号(" + stockOutModel.getDeliveryOutBillNumber() + ")己存在有对应的的出仓单(出仓单编号：" + out.getId() + ")。");
                    }
                }
            }
        }


        List<StockOutDetailModel> stockOutDetailModelList = null;
        if (StringUtils.isNotBlank(stockOutModel.getDetailListJson())) {
            stockOutDetailModelList = JSON.parseObject(stockOutModel.getDetailListJson(),
                    new TypeReference<List<StockOutDetailModel>>() {
                    });
            for (StockOutDetailModel detailModel : stockOutDetailModelList) {
                if (stockOutModel.getStockOutType() != StockOutTypeEnum.SALE.getCode() && detailModel.getOutQty() < 1) {
                    throw new Exception("商品出仓数量不能小于1.");
                }
            }
        }

        stockOut.setCreateTime(new Date());
        erpStockOutMapper.insert(stockOut);

        if (stockOutModel.getStockOutType() == 2
                && StringUtils.isNotBlank(stockOutModel.getDeliveryOutBillNumber())) {//自提
            erpStockOutMapper.updateShopTakeDeliveryStockOutStatus(Long.parseLong(stockOutModel.getDeliveryOutBillNumber()), 0);
        }

        if (StringUtils.isNotBlank(stockOutModel.getDetailListJson()) && stockOutDetailModelList != null) {
            ErpStockOutDetail detail;
            for (StockOutDetailModel detailModel : stockOutDetailModelList) {
                detail = new ErpStockOutDetail();
                BeanUtils.copyProperties(detailModel, detail);
                detail.setStockOutId(stockOut.getId());
                erpStockOutDetailMapper.insert(detail);
            }
        }

        return stockOut;
    }

    @Override
    public void updateStockOut(StockOutModel stockOutModel) throws Exception {

        ErpStockOut stockOut = erpStockOutMapper.selectById(stockOutModel.getId());
        if (stockOut == null) {
            throw new Exception("找不到对应的出仓单信息。");
        }

        if (stockOut.getStatus() != 0) {
            throw new Exception("此出仓单不是可修改状态。");
        }

        if (stockOut.getStockOutType() == 0
                && stockOut.getOrderDeliveryId() != null) {//销售类型
            int orderDeliveryStatus = erpStockOutMapper.getShopOrderDeilveryStatus(stockOut.getOrderDeliveryId());
            if (orderDeliveryStatus != 7) {
                //发货单不是待发货状态
                throw new Exception("关联的发货单" + stockOut.getOrderDeliveryId() + "状态不是待审批状态！");
            }
        }

        if (StringUtils.isBlank(stockOutModel.getDetailListJson())) {
            throw new Exception("商品不能为空！");
        }

        List<StockOutDetailModel> stockOutDetailModelList = JSON.parseObject(stockOutModel.getDetailListJson(),
                new TypeReference<List<StockOutDetailModel>>() {
                });


        ErpSubInventory inventory;
        for (StockOutDetailModel detailModel : stockOutDetailModelList) {
            if (detailModel.getProductId() == null) {
                throw new Exception("商品不能为空！");
            }

            inventory = getSubInventory(stockOut.getWarehouseId(), stockOut.getWarehouseSubId(), detailModel.getProductId(), detailModel.getSkuStockId());
            if (inventory == null) {
                throw new Exception("编号为" + detailModel.getProductId() + "商品找不对应的库存记录！");
            }
//			if (inventory.getStockQuantity() < detailModel.getOutQty()) {
//				throw new Exception("编号为" + detailModel.getProductId() + "商品的出仓数量超过库存数量！");
//			}
        }

        stockOut.setWarehouseId(stockOutModel.getWarehouseId());
        stockOut.setWarehouseSubId(stockOutModel.getWarehouseSubId());
        stockOut.setStockOutType(stockOut.getStockOutType());
        stockOut.setOutTime(stockOutModel.getOutTime());
        stockOut.setStatus(stockOutModel.getStatus());

        stockOut.setOrderDeliveryId(stockOutModel.getOrderDeliveryId());
        stockOut.setDeliveryOutBillNumber(stockOutModel.getDeliveryOutBillNumber());
        stockOut.setExpressCompany(stockOutModel.getExpressCompany());
        stockOut.setExpressNo(stockOutModel.getExpressNo());
        stockOut.setRemark(stockOutModel.getRemark());

        stockOut.setOtherFile(stockOutModel.getOtherFile());

        LambdaUpdateWrapper<ErpStockOut> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(ErpStockOut::getWarehouseId, stockOutModel.getWarehouseId())
                .set(ErpStockOut::getStockOutType, stockOutModel.getStockOutType())
                .set(ErpStockOut::getOutTime, stockOutModel.getOutTime())
                .set(ErpStockOut::getStatus, stockOutModel.getStatus())
                .set(ErpStockOut::getOrderDeliveryId, stockOutModel.getOrderDeliveryId())
                .set(ErpStockOut::getDeliveryOutBillNumber, stockOutModel.getDeliveryOutBillNumber())
                .set(ErpStockOut::getExpressCompany, stockOutModel.getExpressCompany())
                .set(ErpStockOut::getExpressNo, stockOutModel.getExpressNo())
                .set(ErpStockOut::getRemark, stockOutModel.getRemark())
                .set(ErpStockOut::getOtherFile, stockOutModel.getOtherFile())
                .eq(ErpStockOut::getId, stockOut.getId());

        erpStockOutMapper.update(stockOut, updateWrapper);
//		erpStockOutMapper.updateById(stockOut);
        //销售类型
//		if (stockOut.getStockOutType() == 0 &&
//				stockOutModel.getOrderDeliveryId() != null) {
//			JSONObject jsonObject = new JSONObject();
//			jsonObject.put("id", stockOut.getExpressCompany());
//			jsonObject.put("deliverySn", stockOut.getExpressNo());
//			JSONArray jsonArr = new JSONArray();
//			jsonArr.add(jsonObject);
//
//			erpStockOutMapper.updateShopOrderDeliveryByDeliveryId(stockOutModel.getOrderDeliveryId(), jsonArr.toJSONString());
//		}


        Map<String, Object> deleteParamMap = new HashMap<>();
        deleteParamMap.put("stock_out_id", stockOut.getId());
        erpStockOutDetailMapper.deleteByMap(deleteParamMap);

        ErpStockOutDetail detail;
        for (StockOutDetailModel detailModel : stockOutDetailModelList) {
            detail = new ErpStockOutDetail();
            detail.setProductId(detailModel.getProductId());
            detail.setSkuStockId(detailModel.getSkuStockId());
            detail.setUnitId(detailModel.getUnitId());
            detail.setOutQty(detailModel.getOutQty());
            detail.setStockOutId(stockOut.getId());

            erpStockOutDetailMapper.insert(detail);
        }

    }

    @Override
    public boolean deleteStockOut(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return false;
        }

        Map<String, Object> deleteParamMap;
        int deleteResult = 0;
        for (Long id : ids) {
            if (erpStockOutMapper.selectById(id).getStatus() != 0) {
                continue;
            }

            deleteParamMap = new HashMap<>();
            deleteParamMap.put("stock_out_id", id);
            erpStockOutDetailMapper.deleteByMap(deleteParamMap);

            deleteResult = erpStockOutMapper.deleteById(id);
        }

        return deleteResult > 0;

    }

    @Override
    public void editExpress(StockOutModel stockOutModel) throws Exception {

        ErpStockOut stockOut = erpStockOutMapper.selectById(stockOutModel.getId());
        if (stockOut == null) {
            throw new Exception("找不到对应的出仓单信息。");
        }

        if (StringUtils.isNotBlank(stockOut.getExpressNo())) {
            throw new Exception("此出仓单物流信息已存在，不可再修改。");
        }

        stockOut.setOutTime(stockOutModel.getOutTime());
        stockOut.setExpressCompany(stockOutModel.getExpressCompany());
        stockOut.setExpressNo(stockOutModel.getExpressNo());
        AreaAndPhone areaAndPhone = erpStockOutMapper.getMemberPhone(stockOut.getDeliveryOutBillNumber());
        erpStockOutMapper.updateById(stockOut);
        StockOutModel queryModel = new StockOutModel();
        queryModel.setId(stockOutModel.getId());
        List<StockOutModel> list = erpStockOutMapper.selectStockOut(queryModel);
        logger.info("=== sendMessage 1=====");
        for (StockOutModel item : list) {
            SmsMessageLogistics smsMessageLogistics = new SmsMessageLogistics();
            smsMessageLogistics.setExpressCompanyName(item.getExpressCompanyName());
            smsMessageLogistics.setExpressNo(item.getExpressNo());
            smsMessageLogistics.setOrderSn(item.getDeliveryOutBillNumber());
            logger.info("===sendMessage 2=====");
            sendMessage(smsMessageLogistics, areaAndPhone);
//			boolean isSuccess = sendMessage(smsMessageLogistics,areaAndPhone);
//			if(!isSuccess){
//				//throw new ApiException("send sms error!");
//			}
        }

        //销售类型
        if (stockOut.getStockOutType() == 0 &&
                stockOut.getOrderDeliveryId() != null) {
            //TODO
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", stockOutModel.getExpressCompany());
            jsonObject.put("deliverySn", stockOutModel.getExpressNo());
            jsonObject.put("pic", stockOutModel.getFiles());
            JSONArray jsonArr = new JSONArray();
            jsonArr.add(jsonObject);

            erpStockOutMapper.updateShopOrderDeliveryByDeliveryId(stockOut.getOrderDeliveryId(), jsonArr.toJSONString());
        }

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
        if (status != null) {
            queryWrapper.eq(ErpStockOut::getStatus, status);
        }
        return this.list(queryWrapper);
    }

    @Override
    public List<ErpStockOut> getBytakeOrderId(Long orderId, Integer status) {
        return erpStockOutMapper.getBytakeOrderId(orderId, status);
    }


//	public AreaAndPhone getMemberPhone(String ordersn) {
//		return erpStockOutMapper.getMemberPhone(ordersn);
//	}

    @Override
    public Map<String, Object> getReportMap(Long id) {
        Map<String, Object> reportMap = new HashMap<>();
        ErpStockOut stockOut = super.getById(id);
        if (stockOut != null) {
            ErpWarehouse warehouse = warehouseSevice.getById(stockOut.getWarehouseId());
            if (warehouse != null) {
                reportMap.put("warehouse", warehouse.getName());
            }
            ErpWarehouseSub subWarehouse = erpWarehouseSubService.getById(stockOut.getWarehouseSubId());
            if (subWarehouse != null) {
                reportMap.put("subWarehouse", subWarehouse.getName());
            }
            reportMap.put("outType", StockOutTypeEnum.convert(stockOut.getStockOutType()).getInfo());

            reportMap.put("stockOutSn", stockOut.getDeliveryOutBillNumber());
            reportMap.put("createTime", DateFormatUtils.format(stockOut.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            SysUser user = sysUserService.selectUserById(stockOut.getCreator());
            if (user != null) {
                reportMap.put("creator", user.getUserName());
            }
            SysUser sysUser = sysUserService.selectUserById(stockOut.getApprover());
            if (sysUser != null) {
                reportMap.put("approveTime", DateFormatUtils.format(stockOut.getApproveTime(), "yyyy-MM-dd HH:mm:ss"));
                reportMap.put("approve", sysUser.getUserName());
            }
            reportMap.put("remark", stockOut.getRemark());
            List<StockOutDetailModel> erpStockOutDetail = this.iErpStockOutDetailService.getStockOutDetailByStockOutId(id);
            erpStockOutDetail.forEach(stockOutDetailModel -> {
                stockOutDetailModel.setSpData(ErpCommonUtil.getSpecStringBySpData(stockOutDetailModel.getSpData()));
                if (stockOut.getStockOutType() != 0 && stockOut.getStockOutType() != 2 && stockOut.getStockOutType() != 4) {
                    stockOutDetailModel.setLockQty(stockOutDetailModel.getStockQty());
                }
            });
            reportMap.put("orderList", erpStockOutDetail);
        }
        return reportMap;
    }

    @Override
    public boolean cancelStockOut(Long stockOutId) {
        ErpStockOut stockOut = this.getById(stockOutId);
        if (stockOut == null) {
            throw new RuntimeException("该出仓单不存在");
        }
        if (StockOutStatusEnum.APPROVED.getCode() != stockOut.getStatus()) {
            throw new RuntimeException("该出仓单不处于已审核状态，不能取消");
        }

        List<StockOutDetailModel> stockOutDetailList = erpStockOutDetailMapper.getStockOutDetailByStockOutId(stockOutId);
        List<ShopOrderDeliveryItemModel> deliveryItemList = erpStockOutMapper.getOrderDeliveryItemByOrderDeliveryId(stockOut.getOrderDeliveryId());
        for (StockOutDetailModel detail : stockOutDetailList) {
            String detailModeKey = ""+detail.getProductId()+(detail.getSkuStockId() == null ? -1 : detail.getSkuStockId());
            Integer cancelOutQty = detail.getOutQty();//实际取消可出仓数
            for (ShopOrderDeliveryItemModel deliveryItemModel : deliveryItemList) {
                String key = ""+deliveryItemModel.getProductId()+(deliveryItemModel.getProductSkuId() == null ? -1 : deliveryItemModel.getProductSkuId());
                if (detailModeKey.equals(key)) {
                    if(cancelOutQty > 0) {//分配完的就不继续了
                        Integer itemOutQty = deliveryItemModel.getOutQty();
                        if(itemOutQty <= 0) continue;
                        if (cancelOutQty >= itemOutQty) {
                            deliveryItemModel.setOutQty(0);
                            deliveryItemModel.setToOutQty(deliveryItemModel.getToOutQty()+itemOutQty);
                            cancelOutQty -= itemOutQty;
                        } else {
                            deliveryItemModel.setOutQty(itemOutQty-cancelOutQty);
                            deliveryItemModel.setToOutQty(deliveryItemModel.getToOutQty()+cancelOutQty);
                            cancelOutQty = 0;
                        }
                        erpStockOutMapper.updateShopOrderDeliveryItem(deliveryItemModel.getId(),
                                deliveryItemModel.getToOutQty(), deliveryItemModel.getOutQty());
                    }
                }
            }
        }
        stockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
        return this.updateById(stockOut);
    }

    @Override
    public boolean cancelStockOutByOrderId(Long orderId) {
        return baseMapper.cancelStockOutByOrderId(orderId);
    }

    @Override
    public DeliveryModel getDetailById(Long id) {
        ErpStockOut erpStockOut = this.getById(id);
		/*if (wayBillInfo.getWaybillNumber() != null) {
			System.out.println("wayBillInfo"+wayBillInfo);
			List<WayBillInfoModel> array = JSONArray.parseArray(wayBillInfo.getWaybillNumber(),WayBillInfoModel.class);
			return array;
		}else{
			return null;
		}*/
        return erpStockOutMapper.getWayBillInfo(erpStockOut.getOrderDeliveryId());
    }

    @Override
    public int getShopTakeDeilveryStatus(Long takeDeliveryId) {
        return baseMapper.getShopTakeDeilveryStatus(takeDeliveryId);
    }

    @Override
    public List<Long> checkOrderDeliveryIsAllOut(Long orderDeliveryId) {
        return baseMapper.checkOrderDeliveryIsAllOut(orderDeliveryId);
    }

    @Override
    public int updateShopOrderDeliverStatus(Long orderDeliveryId, Integer status, Date operatingTime) {
        return baseMapper.updateShopOrderDeliverStatus(orderDeliveryId, status, operatingTime);
    }

    @Override
    public int updateShopOrderStatusWarehouseSubId(String orderSn, Integer status, Long warehouseSubId) {
        return baseMapper.updateShopOrderStatusWarehouseSubId(orderSn, status, warehouseSubId);
    }


    public boolean sendMessage(SmsMessageLogistics smsMessageLogistics, AreaAndPhone areaAndPhone) {
        logger.info("===in sendMessage=====");
        boolean isSendSms = Boolean.parseBoolean(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_IS_SEND_SMS));
        //boolean isSendLogisticsInformSms = Boolean.parseBoolean(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_IS_SEND_LOGISTICS_INFORM_SMS));

        boolean isSuccess = false;

        // 用sys_config设置的短信模板组装短信内容
        String SMS_URL = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_URL_KEY);
        String SMS_MERID = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_MERID_KEY);
        String SMS_SECRETKEY = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_SECRETKEY_KEY);
        String SMS_MESSAGE = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_MESSAGE_LOGISTICS_INFORM_TEMPLATE_ZH_KEY);
        String messageContent;
        messageContent = MessageFormat.format(SMS_MESSAGE, smsMessageLogistics.getOrderSn(), smsMessageLogistics.getExpressCompanyName(), smsMessageLogistics.getExpressNo());
        logger.info(messageContent);
        if (isSendSms) {
            logger.info("===Send sms START=====");
            isSuccess = SendSmsUtils.sendVerifyCode(areaAndPhone.getAreaCode() + "-" + areaAndPhone.getPhone(), messageContent, SMS_URL, SMS_MERID, SMS_SECRETKEY);
            System.out.println(areaAndPhone);
            System.out.println(messageContent);
            logger.info(String.valueOf(isSuccess));
            logger.info("===Send sms END=====");
        } else {
            logger.info("===error not open send=====");
        }
        return isSuccess;
    }


}
