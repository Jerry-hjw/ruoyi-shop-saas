package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.DiscountTypeEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderPayStatusEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.model.StockInDetailModel;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpPurchaseOrderMapper;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderModel;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.domain.*;
import com.ruoyi.system.service.ISysUserService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 【采购单】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Service
public class ErpPurchaseOrderServiceImpl extends ServiceImpl<ErpPurchaseOrderMapper, ErpPurchaseOrder> implements IErpPurchaseOrderService {

    private final Logger logger = LoggerFactory.getLogger(ErpPurchaseOrderServiceImpl.class);

    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;
    @Autowired
    private IErpSupplierService erpSupplierService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IErpInventoryService inventoryService;

    @Autowired
    private IErpPurchasePaymentPlanService erpPurchasePaymentPlanService;
    @Autowired
    private IErpPurchasePaymentApplyService erpPurchasePaymentApplyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePurchaseOrder(ErpPurchaseOrderModel purchaseOrderModel) {
//        try {
        if (StringUtils.isBlank(purchaseOrderModel.getPurchaseOrderDetailListJson())) {
            throw new RuntimeException("该采购单商品信息为空");
        }
        List<ErpPurchaseOrderDetailModel> purchaseOrderDetailList = JSONObject.parseArray(purchaseOrderModel.getPurchaseOrderDetailListJson(), ErpPurchaseOrderDetailModel.class);
        if (purchaseOrderDetailList == null || purchaseOrderDetailList.size() == 0) {
            throw new RuntimeException("该采购单商品信息为空");
        }
        Boolean snExists = purchaseOrderSnExists(purchaseOrderModel.getId(), purchaseOrderModel.getPurchaseOrderSn());
        if (snExists) {
            throw new RuntimeException("该原始采购单已经录入，请勿重复创建");
        }

        ErpPurchaseOrder purchaseOrder;
        BigDecimal totalAmount = BigDecimal.ZERO,discountAmount ,totalPurchasePrice = BigDecimal.ZERO;
        for (ErpPurchaseOrderDetailModel erpPurchaseOrderDetailModel : purchaseOrderDetailList) {
            BigDecimal itemPurAmount=erpPurchaseOrderDetailModel.getPrice().multiply(new BigDecimal(erpPurchaseOrderDetailModel.getPurchaseQuantity()));
            totalAmount=totalAmount.add(itemPurAmount).setScale(2, RoundingMode.HALF_UP);
            BigDecimal itemDisAmount = erpPurchaseOrderDetailModel.getPurchasePrice().multiply(new BigDecimal(erpPurchaseOrderDetailModel.getPurchaseQuantity()));
            totalPurchasePrice=totalPurchasePrice.add(itemDisAmount).setScale(2, RoundingMode.HALF_UP);
        }
        discountAmount = totalAmount.subtract(totalPurchasePrice).setScale(2, RoundingMode.HALF_UP);
        BigDecimal payableAmount = totalAmount.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);


        if (purchaseOrderModel.getId() == null) {
            purchaseOrder = new ErpPurchaseOrder();
            purchaseOrder.setTitle(purchaseOrderModel.getTitle());
            purchaseOrder.setPurchaseOrderSn(purchaseOrderModel.getPurchaseOrderSn());
            purchaseOrder.setSupplierId(purchaseOrderModel.getSupplierId());
            purchaseOrder.setCreator(purchaseOrderModel.getCreator());
            purchaseOrder.setCreateTime(new Date());
            purchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.WAITING_TO_PAY.getCode());
            purchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.CREATED.getCode());
            purchaseOrder.setRemark(purchaseOrderModel.getRemark());
            purchaseOrder.setOriginalSupplier(purchaseOrderModel.getOriginalSupplier());
            purchaseOrder.setCurrency(purchaseOrderModel.getCurrency());
            purchaseOrder.setExchangeRate(purchaseOrderModel.getExchangeRate());
            purchaseOrder.setWarehouseType(purchaseOrderModel.getWarehouseType());
            purchaseOrder.setAttachmentPath(purchaseOrderModel.getAttachmentPath());
            purchaseOrder.setDiscountType(purchaseOrderModel.getDiscountType());
            purchaseOrder.setTotalAmount(totalAmount);
            purchaseOrder.setDiscountAmount(discountAmount);
            purchaseOrder.setPayableAmount(payableAmount);
            super.save(purchaseOrder);
        } else {
            purchaseOrder = super.getById(purchaseOrderModel.getId());
            if (purchaseOrder == null) {
                throw new RuntimeException("采购单:" + purchaseOrderModel.getId() + "不存在！");
            }
            if (!ErpPurchaseOrderStatusEnum.CREATED.getCode().equals(purchaseOrder.getStatus())) {
                throw new RuntimeException("该采购单不处于可修改状态");
            }
            purchaseOrder.setTitle(purchaseOrderModel.getTitle());
            purchaseOrder.setPurchaseOrderSn(purchaseOrderModel.getPurchaseOrderSn());
            purchaseOrder.setSupplierId(purchaseOrderModel.getSupplierId());
//                purchaseOrder.setCreator(purchaseOrderModel.getCreator());
//                purchaseOrder.setCreateTime(new Date());
//                purchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.CREATED.getCode());
            purchaseOrder.setRemark(purchaseOrderModel.getRemark());
            purchaseOrder.setOriginalSupplier(purchaseOrderModel.getOriginalSupplier());
            purchaseOrder.setCurrency(purchaseOrderModel.getCurrency());
            purchaseOrder.setExchangeRate(purchaseOrderModel.getExchangeRate());
//                purchaseOrder.setWarehouseType(purchaseOrderModel.getWarehouseType());
            purchaseOrder.setAttachmentPath(purchaseOrderModel.getAttachmentPath());
            purchaseOrder.setDiscountType(purchaseOrderModel.getDiscountType());
            purchaseOrder.setTotalAmount(totalAmount);
            purchaseOrder.setDiscountAmount(discountAmount);
            purchaseOrder.setPayableAmount(payableAmount);
            super.updateById(purchaseOrder);
            erpPurchaseOrderDetailService.remove(new LambdaQueryWrapper<ErpPurchaseOrderDetail>()
                    .eq(ErpPurchaseOrderDetail::getPurchaseId, purchaseOrder.getId()));
        }
        savePurchaseOrderDetail(purchaseOrder, purchaseOrderDetailList, purchaseOrderModel.getDiscountPercentage());
        /*}catch (Exception e){
            logger.info(e.getMessage(), e);
        }*/


    }

    @Override
    public ErpPurchaseOrderModel getModelById(Long id) {
        ErpPurchaseOrderModel purchaseOrderModel = new ErpPurchaseOrderModel();
        ErpPurchaseOrder purchaseOrder = super.getById(id);
        BeanUtils.copyProperties(purchaseOrder, purchaseOrderModel);
        List<ErpPurchaseOrderDetailModel> purchaseOrderDetailModelList = baseMapper.getDetailModel(id);
        if (purchaseOrderDetailModelList != null && purchaseOrderDetailModelList.size() > 0) {
            for (ErpPurchaseOrderDetailModel model : purchaseOrderDetailModelList) {
                if (StringUtils.isNotEmpty(model.getSpData())) {
                    model.setSpDataName(jsonToStr(model.getSpData()));
                }
                model.calSumAmt();
            }
            BigDecimal discountPercentage = BigDecimal.ZERO;
            if (DiscountTypeEnum.FULL_ORDER.getCode().equals(purchaseOrder.getDiscountType())) {
                 discountPercentage = purchaseOrderDetailModelList.stream().map(i -> {
                    if (i.getDiscountPercentage().compareTo(BigDecimal.ZERO) > 0) {
                        return i.getDiscountPercentage();
                    }
                    return BigDecimal.ZERO;
                }).collect(Collectors.toList()).get(0);

            }
            purchaseOrderModel.setDiscountPercentage(discountPercentage);
        }
        purchaseOrderModel.setPurchaseOrderDetailList(purchaseOrderDetailModelList);
        return purchaseOrderModel;
    }

    @Override
    public Map<String, Object> getReportMap(Long id) {
        Map<String, Object> reportMap = new HashMap<>();
        ErpPurchaseOrder purchaseOrder = super.getById(id);
        if (purchaseOrder != null) {
            ErpSupplier supplier = erpSupplierService.getById(purchaseOrder.getSupplierId());
            if (supplier != null) {
                reportMap.put("supplier", supplier.getName());
            }
            SysUser user = sysUserService.selectUserById(purchaseOrder.getCreator());
            if (user != null) {
                reportMap.put("creator", user.getUserName());
            }
            SysUser sysUser = sysUserService.selectUserById(purchaseOrder.getApprove());
            if (sysUser != null) {
                reportMap.put("approveTime", DateFormatUtils.format(purchaseOrder.getApproveTime(), "yyyy-MM-dd HH:mm:ss"));
                reportMap.put("approve", sysUser.getUserName());
            }
            String currency = purchaseOrder.getCurrency();
            //交易币种
            String purchaseOrderCurrency = baseMapper.getTxCurrencyNameByCode(currency);
            //币种
            reportMap.put("currency", currency);
            reportMap.put("settlementCcy", platformCurrency);

            String settlementCcyName = baseMapper.getTxCurrencyNameByCode(platformCurrency);
            String sumPriceName = "小计金额（" + currency + ")";
            String sumPurchasePriceName = "小计金额（" + platformCurrency + ")";
            String tariffAmountName = "单支关税（" + platformCurrency + ")";
            String sumTariffAmountName = "小计关税（" + platformCurrency + ")";
            reportMap.put("sumPriceName", sumPriceName);
            reportMap.put("sumPurchasePriceName", sumPurchasePriceName);
            reportMap.put("tariffAmountName", tariffAmountName);
            reportMap.put("sumTariffAmountName", sumTariffAmountName);


            reportMap.put("purchaseOrderSn", purchaseOrder.getPurchaseOrderSn());

            if (purchaseOrder.getOriginalSupplier().equals("undefined")) {
                reportMap.put("originalSupplier", "");
            } else {
                reportMap.put("originalSupplier", purchaseOrder.getOriginalSupplier());
            }

            reportMap.put("title", purchaseOrder.getTitle());
            reportMap.put("warehouseType", WarehouseTypeEnum.convert(purchaseOrder.getWarehouseType()).getInfo());
            reportMap.put("remark", purchaseOrder.getRemark());
            reportMap.put("currencyName", purchaseOrderCurrency);
            reportMap.put("settlementCcyName", settlementCcyName);
            reportMap.put("discountType", Objects.requireNonNull(DiscountTypeEnum.convert(purchaseOrder.getDiscountType())).getInfo());

            DecimalFormat df = new DecimalFormat("0.######");
            reportMap.put("exchangeRate", purchaseOrder.getExchangeRate() != null ? df.format(purchaseOrder.getExchangeRate()) : "");
            reportMap.put("actualExchangeRate", purchaseOrder.getActualExchangeRate() != null ? df.format(purchaseOrder.getActualExchangeRate()) : "");
            List<ErpPurchaseOrderDetailModel> list = new ArrayList<>();
            BigDecimal sumOtherAmount = BigDecimal.ZERO;
            BigDecimal sumLocalAmount = BigDecimal.ZERO;
            BigDecimal sumSingleTariff = BigDecimal.ZERO;
            BigDecimal sumTariff = BigDecimal.ZERO;
            BigDecimal sumBottle = BigDecimal.ZERO;
//            BigDecimal sumBox = BigDecimal.ZERO;
            int sumBox = 0;


            List<ErpPurchaseOrderDetailModel> purchaseOrderDetailModelList = erpPurchaseOrderDetailService.getDetailByPurchaseId(purchaseOrder.getId());
            for (ErpPurchaseOrderDetailModel purchaseOrderDetailModel : purchaseOrderDetailModelList) {
                if (StringUtils.isNotBlank(purchaseOrderDetailModel.getSpData())) {
                    purchaseOrderDetailModel.setSpData(ErpCommonUtil.getSpecStringBySpData(purchaseOrderDetailModel.getSpData()));
                }
                if (!DiscountTypeEnum.FULL_ORDER.getCode().equals(purchaseOrder.getDiscountType())) {
                    reportMap.put("discountPercentage", BigDecimal.ZERO);
                } else {
                    reportMap.put("discountPercentage", purchaseOrderDetailModel.getDiscountPercentage());
                }
                BigDecimal count = new BigDecimal(purchaseOrderDetailModel.getPackingQty()*purchaseOrderDetailModel.getPurchaseQuantity());
                purchaseOrderDetailModel.setCount(String.valueOf(count));
                purchaseOrderDetailModel.calSumAmt();
                sumBottle = sumBottle.add(count);
                sumOtherAmount = sumOtherAmount.add(purchaseOrderDetailModel.getSumPrice()).setScale(2, RoundingMode.HALF_UP);
                sumLocalAmount = sumLocalAmount.add(purchaseOrderDetailModel.getSumPurchasePrice()).setScale(2, RoundingMode.HALF_UP);
                sumSingleTariff = sumSingleTariff.add(purchaseOrderDetailModel.getTariffAmount()).setScale(2, RoundingMode.HALF_UP);
                sumTariff = sumTariff.add(purchaseOrderDetailModel.getSumTariffAmount()).setScale(2, RoundingMode.HALF_UP);

                //复合商品
                if (purchaseOrderDetailModel.getProductIsRemovable() == 1) {
                    list.add(purchaseOrderDetailModel);
                }
            }
            for (ErpPurchaseOrderDetailModel erpPurchaseOrderDetailModel : list) {
                sumBox += erpPurchaseOrderDetailModel.getPurchaseQuantity();
            }
            reportMap.put("sumBox", sumBox);
            reportMap.put("sumBottle", sumBottle);
            reportMap.put("sumOtherAmount", sumOtherAmount);
            reportMap.put("sumLocalAmount", sumLocalAmount);
            reportMap.put("sumSingleTariff", sumSingleTariff);
            reportMap.put("sumTariff", sumTariff);

            reportMap.put("orderList", purchaseOrderDetailModelList);
        }
        return reportMap;
    }

    @Override
    public Integer checkProductExist(Long productId) {
        return baseMapper.checkProductExist(productId);
    }


    @Override
    public Long getPurchaseQty(Integer erpPurchaseOrderStatus, Integer erpPurchaseOrderDeliveryStatus, Long productId, Long skuId) {
        return baseMapper.getPurchaseQty(erpPurchaseOrderStatus, erpPurchaseOrderDeliveryStatus, productId, skuId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean ApprovePurchaseOrder(ErpPurchaseOrder purchaseOrderModel) {
        boolean result = false;
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            long warehouseID = erpPlatformService.getDefaultWarehouseID(purchaseOrderModel.getWarehouseType());

            ErpInventory inventory;
            List<ErpPurchaseOrderDetailModel> purchaseOrderDetailModelList = erpPurchaseOrderDetailService.getDetailByPurchaseId(purchaseOrderModel.getId());
            for (ErpPurchaseOrderDetailModel erpPurchaseOrderDetailModel : purchaseOrderDetailModelList) {
                inventory = getInventory(warehouseID, erpPurchaseOrderDetailModel.getProductId(), erpPurchaseOrderDetailModel.getProductSkuId());
                if (inventory == null) {
                    inventory = new ErpInventory(warehouseID, erpPurchaseOrderDetailModel.getProductId(), erpPurchaseOrderDetailModel.getProductSkuId(),
                            erpPurchaseOrderDetailModel.getUnitId(), 0);
                }
                Integer purchaseQty = inventory.getPurchaseQuantity() == null ? 0 : inventory.getPurchaseQuantity();
                inventory.setPurchaseQuantity(purchaseQty + erpPurchaseOrderDetailModel.getPurchaseQuantity());
                if (inventory.getId() == null) {
                    inventoryService.save(inventory);
                } else {
                    inventoryService.updateById(inventory);
                }
            }
            purchaseOrderModel.setStatus(ErpPurchaseOrderStatusEnum.APPROVED.getCode());
            updateById(purchaseOrderModel);
            result = true;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
        return result;
    }

    public Boolean purchaseOrderSnExists(Long purchaseId,String purchaseOrderSn) {
        LambdaQueryWrapper<ErpPurchaseOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchaseOrder::getPurchaseOrderSn, purchaseOrderSn);
        lqw.in(ErpPurchaseOrder::getStatus, Arrays.asList(
                ErpPurchaseOrderStatusEnum.CREATED.getCode(),
                ErpPurchaseOrderStatusEnum.APPROVED.getCode(),
                ErpPurchaseOrderStatusEnum.COMPETED.getCode()));
        if (purchaseId != null) {
            lqw.ne(ErpPurchaseOrder::getId, purchaseId);
        }
        return count(lqw)>0;
    }


    @Override
    public boolean cancelPurchaseOrder(ErpPurchaseOrder erpPurchaseOrder) {
        boolean result;
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
//            int orderStatus = erpPurchaseOrder.getStatus();
            long purchaseOrderID = erpPurchaseOrder.getId();
            long warehouseID = erpPlatformService.getDefaultWarehouseID(erpPurchaseOrder.getWarehouseType());
            ErpInventory inventory;
            List<ErpInventory> erpInventoryList=new ArrayList<>();
            List<ErpPurchaseOrderDetailModel> purchaseOrderDetailModelList = erpPurchaseOrderDetailService.getDetailByPurchaseId(purchaseOrderID);
            for (ErpPurchaseOrderDetailModel erpPurchaseOrderDetailModel : purchaseOrderDetailModelList) {
                inventory = getInventory(warehouseID, erpPurchaseOrderDetailModel.getProductId(), erpPurchaseOrderDetailModel.getProductSkuId());
                if (inventory == null) {
                    //临时处理，为了应付上线前审批通过的采购单，但商品未进过仓的旧采购单数据
                    continue;
//                        throw new RuntimeException("系统错误，产品编号："+erpPurchaseOrderDetailModel.getProductId()+" 找不到对应的库存记录！");
                }
                inventory.setPurchaseQuantity(inventory.getPurchaseQuantity() - erpPurchaseOrderDetailModel.getPurchaseQuantity());
                if (inventory.getPurchaseQuantity() < 0) {
                    throw new RuntimeException("数据异常，产品编号：" + erpPurchaseOrderDetailModel.getProductId() + " 已采购数不能小于0！");
                }
                erpInventoryList.add(inventory);
            }
            inventoryService.updateBatchById(erpInventoryList);
            erpPurchaseOrder.setStatus(ErpPurchaseOrderStatusEnum.CANCELLED.getCode());
            result = updateById(erpPurchaseOrder);


        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        } finally {
            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
            logger.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
        }
        return result;
    }

    private ErpInventory getInventory(Long warehouseId, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpInventory::getWarehouseId, warehouseId);
        lqw.eq(ErpInventory::getProductId, productId);
        if (skuStockId != null) {
            lqw.eq(ErpInventory::getSkuStockId, skuStockId);
        }else{
            lqw.isNull(ErpInventory::getSkuStockId);
        }
        return this.inventoryService.getOne(lqw);
    }

    private void savePurchaseOrderDetail(ErpPurchaseOrder purchaseOrder, List<ErpPurchaseOrderDetailModel> purchaseOrderDetailList, BigDecimal discountPercent) {
        List<ErpPurchaseOrderDetail> UpateList = new ArrayList<>();
        for (ErpPurchaseOrderDetailModel detailModel : purchaseOrderDetailList) {
            ErpPurchaseOrderDetail purchaseOrderDetail = new ErpPurchaseOrderDetail();
            if (DiscountTypeEnum.FULL_ORDER.getCode().equals(purchaseOrder.getDiscountType())) {
                purchaseOrderDetail.setDiscountPercentage(discountPercent);
            } else if (DiscountTypeEnum.NO_DISCOUNT.getCode().equals(purchaseOrder.getDiscountType())) {
                purchaseOrderDetail.setDiscountPercentage(BigDecimal.ZERO);
            } else {
                purchaseOrderDetail.setDiscountPercentage(detailModel.getDiscountPercentage());
            }
            BigDecimal discount = new BigDecimal(1).subtract(detailModel.getDiscountPercentage().divide(new BigDecimal(100), 4, RoundingMode.HALF_UP));
            purchaseOrderDetail.setPurchaseId(purchaseOrder.getId());
            purchaseOrderDetail.setProductId(detailModel.getProductId());
            purchaseOrderDetail.setSkuStockId(detailModel.getProductSkuId());
            purchaseOrderDetail.setPurchaseQuantity(detailModel.getPurchaseQuantity());
            purchaseOrderDetail.setRemainQuantity(detailModel.getPurchaseQuantity());
            purchaseOrderDetail.setCompleteQuantity(0);
            BigDecimal purchasePrice = detailModel.getPrice().multiply(discount).setScale(2, RoundingMode.HALF_UP);
            purchaseOrderDetail.setPurchasePrice(purchasePrice);
            purchaseOrderDetail.setPrice(detailModel.getPrice());
            purchaseOrderDetail.setUnitId(detailModel.getUnitId());
            purchaseOrderDetail.setTariffAmount(detailModel.getTariffAmount());
            purchaseOrderDetail.setPackingQty(detailModel.getPackingQty());
            purchaseOrderDetail.setTransactionPrice(purchasePrice.multiply(purchaseOrder.getExchangeRate()).setScale(2, RoundingMode.HALF_UP));
            purchaseOrderDetail.setDeliveryStatus(CommonStatus.DISABLE.getCode());
            purchaseOrderDetail.setDeliveryQuantity(0);

            UpateList.add(purchaseOrderDetail);
        }
        erpPurchaseOrderDetailService.saveBatch(UpateList);

    }

    @Override
    public Boolean compareAmount(Long purchaseId) {
        //总交易金额
        List<ErpPurchaseOrderDetail> detailList = erpPurchaseOrderDetailService.getPurchaseDetail(purchaseId);
        BigDecimal totalAmount = detailList.stream().map(i ->
            i.getPurchasePrice().multiply(new BigDecimal(i.getPurchaseQuantity())).setScale(2, RoundingMode.HALF_UP))
        .reduce(BigDecimal.ZERO,BigDecimal::add);
        //已计划付款金额

        List<ErpPurchasePaymentPlan> planList = erpPurchasePaymentPlanService.getListByPurchaseID(purchaseId, 0);
        BigDecimal paymentAmountPlan = planList.stream().map(ErpPurchasePaymentPlan::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalAmount.compareTo(paymentAmountPlan) < 0 ;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public void reCalPaymentExhcnageRate(Long purchaseId, Integer orderType) {
        ErpPurchaseOrder erpPurchaseOrder = getById(purchaseId);
        if (erpPurchaseOrder==null){
            throw  new RuntimeException("对不起，采购单号有误！");
        }
        erpPurchaseOrder.setPayedAmount(BigDecimal.ZERO);
        erpPurchaseOrder.setActualExchangeRate(BigDecimal.ZERO);
        erpPurchaseOrder.setPayedAmountHkd(BigDecimal.ZERO);
        updateById(erpPurchaseOrder);
        erpPurchasePaymentPlanService.resetPaymentPlan(purchaseId, orderType);
        List<ErpPurchasePaymentPlan> erpPurchasePaymentPlanList=erpPurchasePaymentPlanService.getListByPurchaseID(purchaseId, 0);
        for (ErpPurchasePaymentPlan erpPurchasePaymentPlan : erpPurchasePaymentPlanList) {
            List<ErpPurchasePaymentApply> erpPurchasePaymentApplyList= erpPurchasePaymentApplyService.getListByPlanID(erpPurchasePaymentPlan.getId());
            for (ErpPurchasePaymentApply erpPurchasePaymentApply : erpPurchasePaymentApplyList) {
                BigDecimal exchangeRate = BigDecimal.ONE;
                BigDecimal amountHkd = erpPurchasePaymentApply.getPayAmount();
                if (!erpPurchasePaymentApply.getCurrency().equals(platformCurrency)) {
                    exchangeRate = erpPurchasePaymentApply.getExchangeRate();
                    amountHkd = erpPurchasePaymentApply.getAmountHkd();
                }
                erpPurchasePaymentPlanService.payAmountFinish(erpPurchasePaymentApply.getPaymentPlanId(),erpPurchasePaymentApply.getCurrency(),
                        erpPurchasePaymentApply.getPayAmount(), exchangeRate,amountHkd);
            }

        }
    }


    @Override
    public void paymentPurchaseAmount(Long purchaseId, BigDecimal payAmount, BigDecimal exchangeRate_HKD, BigDecimal Amount_HKD) {
        ErpPurchaseOrder erpPurchaseOrder = getById(purchaseId);
        if (erpPurchaseOrder==null){
           throw  new RuntimeException("系统错误，找不到相关数据，请和系统管理员联系！");
        }
        BigDecimal oldAmount=erpPurchaseOrder.getPayedAmount();
        BigDecimal newAmount=oldAmount.add(payAmount);
        BigDecimal exchangeRateHKD;
        if (erpPurchaseOrder.getCurrency().equals(platformCurrency)){
            exchangeRateHKD=BigDecimal.ONE;
        }else{
            exchangeRateHKD=oldAmount.multiply(erpPurchaseOrder.getActualExchangeRate()).add(exchangeRate_HKD.multiply(payAmount));
            exchangeRateHKD=exchangeRateHKD.divide(newAmount,6,RoundingMode.HALF_UP);
        }

        erpPurchaseOrder.setPayedAmount(newAmount);
        erpPurchaseOrder.setActualExchangeRate(exchangeRateHKD);
        erpPurchaseOrder.setPayedAmountHkd(erpPurchaseOrder.getPayedAmountHkd().add(Amount_HKD));
        switch (erpPurchaseOrder.getPayedAmount().compareTo(erpPurchaseOrder.getPayableAmount())){
            case -1:
                erpPurchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.PAYING.getCode());
                break;
            case 0:
                BigDecimal exchange_gl;
                erpPurchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.COMPLETE.getCode());
                if (erpPurchaseOrder.getCurrency().equals(platformCurrency)){
                    exchange_gl=BigDecimal.ZERO;
                }else{
                    exchange_gl=erpPurchaseOrder.getPayedAmountHkd().subtract(erpPurchaseOrder.getPayableAmount().multiply(
                            erpPurchaseOrder.getExchangeRate()).setScale(2,RoundingMode.HALF_UP));
                }
                erpPurchaseOrder.setExchangeGl(exchange_gl);
                break;
            case 1:
                logger.error("已付金不能大于应付金额，PurchaseOrder："+ erpPurchaseOrder);
                throw  new RuntimeException("系统错误，请和系统管理员联系！");
        }
        updateById(erpPurchaseOrder);
    }

    public String jsonToStr(String json) {
        StringBuilder s = new StringBuilder();
        List<JSONObject> maps = JSONObject.parseArray(json, JSONObject.class);
        for (JSONObject object : maps) {
            for (String key : object.keySet()) {
                if (!"value".equals(key)) {
                    continue;
                }
                s.append("\t");
                s.append(object.get(key));
            }
        }
        return s.toString();
    }
}
