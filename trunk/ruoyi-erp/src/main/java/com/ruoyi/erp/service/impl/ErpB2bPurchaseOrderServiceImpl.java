package com.ruoyi.erp.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.ErpB2bPurchaseOrderStatusEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderPayStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.erp.mapper.ErpB2bPurchaseOrderMapper;
import com.ruoyi.erp.service.*;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.model.B2bOrderDetailRfidModel;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpB2bPurchaseOrderModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetB2bStockOutRfidRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetB2bStockOutRfidResponseBody;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.system.service.ISysUserService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2023-06-25
 */
@Service
public class ErpB2bPurchaseOrderServiceImpl extends ServiceImpl<ErpB2bPurchaseOrderMapper, ErpB2bPurchaseOrder> implements IErpB2bPurchaseOrderService {


    private final Logger logger = LoggerFactory.getLogger(ErpPurchaseOrderServiceImpl.class);
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Value("${common.platformType}")
    private String platformType;

    @Autowired
    private IErpSupplierService erpSupplierService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IErpB2bPurchaseOrderDetailService erpB2bPurchaseOrderDetailService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpInventoryService inventoryService;
    @Autowired
    private IErpPurchasePaymentPlanService erpPurchasePaymentPlanService;
    @Autowired
    private ForeignPostTools foreignPostTools;

    public boolean purchaseOrderSnExists(String purchaseOrderSn) {
        LambdaQueryWrapper<ErpB2bPurchaseOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpB2bPurchaseOrder::getPurchaseOrderSn, purchaseOrderSn);
        lqw.in(ErpB2bPurchaseOrder::getStatus, Arrays.asList(
                ErpB2bPurchaseOrderStatusEnum.CREATED.getCode(),
                ErpB2bPurchaseOrderStatusEnum.APPROVED.getCode(),
                ErpB2bPurchaseOrderStatusEnum.COMPETED.getCode()));
        return count(lqw)>0;
    }

    @Override
    public Map<String, Object> getReportMap(Long id) {
        Map<String, Object> reportMap = new HashMap<>();
        ErpB2bPurchaseOrder purchaseOrder = super.getById(id);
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
            String incidentalAmountName = "杂费（" + platformCurrency + ")";
            String sumIncidentalAmountName = "小计杂费（" + platformCurrency + ")";
            String sumCostPriceName = "成本单价（" + platformCurrency + ")";
            reportMap.put("sumPriceName", sumPriceName);
            reportMap.put("sumPurchasePriceName", sumPurchasePriceName);
            reportMap.put("tariffAmountName", tariffAmountName);
            reportMap.put("sumTariffAmountName", sumTariffAmountName);
            reportMap.put("incidentalAmountName", incidentalAmountName);
            reportMap.put("sumIncidentalAmountName", sumIncidentalAmountName);
            reportMap.put("sumCostPriceName", sumCostPriceName);
            reportMap.put("purchaseOrderSn", purchaseOrder.getPurchaseOrderSn());
            if (purchaseOrder.getOriginalSupplier() == null) {
                reportMap.put("originalSupplier", "");
            } else {
                reportMap.put("originalSupplier", purchaseOrder.getOriginalSupplier());
            }

            reportMap.put("title", purchaseOrder.getTitle());
            reportMap.put("warehouseType", WarehouseTypeEnum.convert(purchaseOrder.getWarehouseType()).getInfo());
            reportMap.put("remark", purchaseOrder.getRemark());
            reportMap.put("currencyName", purchaseOrderCurrency);
            reportMap.put("settlementCcyName", settlementCcyName);

            DecimalFormat df = new DecimalFormat("0.######");
            reportMap.put("exchangeRate", purchaseOrder.getExchangeRate() != null ? df.format(purchaseOrder.getExchangeRate()) : "");
            List<ErpB2bPurchaseOrderDetailModel> list = new ArrayList<>();
            BigDecimal sumOtherAmount = BigDecimal.ZERO;
            BigDecimal sumLocalAmount = BigDecimal.ZERO;
            BigDecimal sumSingleTariff = BigDecimal.ZERO;
            BigDecimal sumTariff = BigDecimal.ZERO;
            BigDecimal sumBottle = BigDecimal.ZERO;
            BigDecimal sumTariffAmount = BigDecimal.ZERO;
            BigDecimal sumIncidentalAmount = BigDecimal.ZERO;
            BigDecimal sumSingleIncidental = BigDecimal.ZERO;
            BigDecimal sumIncidental = BigDecimal.ZERO;
            BigDecimal sumCostPrice = BigDecimal.ZERO;
            int sumBox = 0;

            List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailModelList = erpB2bPurchaseOrderDetailService.getDetailByPurchaseId(purchaseOrder.getId());
            for (ErpB2bPurchaseOrderDetailModel purchaseOrderDetailModel : purchaseOrderDetailModelList) {
                if (StringUtils.isNotBlank(purchaseOrderDetailModel.getSpData())) {
                    purchaseOrderDetailModel.setSpData(ErpCommonUtil.getSpecStringBySpData(purchaseOrderDetailModel.getSpData()));
                }
                BigDecimal purchaseQty = new BigDecimal(purchaseOrderDetailModel.getQuantity());
                BigDecimal sumPrice = purchaseOrderDetailModel.getPrice().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
                purchaseOrderDetailModel.setSumPrice(sumPrice);
                purchaseOrderDetailModel.setSingleQuantity(purchaseOrderDetailModel.getPackingQty()*purchaseOrderDetailModel.getQuantity());
                BigDecimal count = new BigDecimal(purchaseOrderDetailModel.getPackingQty()*purchaseOrderDetailModel.getQuantity());
                sumBottle = sumBottle.add(count);

                BigDecimal sumTransactionAmount = BigDecimal.ZERO;
                if(purchaseOrderDetailModel.getTransactionAmount() == null){
                    sumTransactionAmount = purchaseOrderDetailModel.getPrice().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
                } else {
                    sumTransactionAmount = purchaseOrderDetailModel.getTransactionAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
                }
                purchaseOrderDetailModel.setSumTransactionAmount(sumTransactionAmount);
                sumLocalAmount = sumLocalAmount.add(sumTransactionAmount);
                sumOtherAmount = sumOtherAmount.add(purchaseOrderDetailModel.getSumPrice()).setScale(2, RoundingMode.HALF_UP);

                if (purchaseOrderDetailModel.getTariffAmount() != null) {
                    sumSingleTariff = sumSingleTariff.add(purchaseOrderDetailModel.getTariffAmount()).setScale(2, RoundingMode.HALF_UP);
                    sumTariffAmount = purchaseOrderDetailModel.getTariffAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
                    purchaseOrderDetailModel.setSumTariffAmount(sumTariffAmount);
                    sumTariff = sumTariff.add(sumTariffAmount).setScale(2, RoundingMode.HALF_UP);
                } else {
                    purchaseOrderDetailModel.setTariffAmount(BigDecimal.ZERO);
                    purchaseOrderDetailModel.setSumTariffAmount(BigDecimal.ZERO);
                }

                if (purchaseOrderDetailModel.getIncidentalAmount() != null) {
                    purchaseOrderDetailModel.setIncidentalAmountSum(purchaseOrderDetailModel.getIncidentalAmount().setScale(2, RoundingMode.HALF_UP));
                    purchaseOrderDetailModel.setSumIncidentalAmount(purchaseOrderDetailModel.getIncidentalAmountSum().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                    sumSingleIncidental = sumSingleIncidental.add(purchaseOrderDetailModel.getIncidentalAmountSum()).setScale(2, RoundingMode.HALF_UP);
                    sumIncidental = sumIncidental.add(purchaseOrderDetailModel.getSumIncidentalAmount()).setScale(2, RoundingMode.HALF_UP);
                } else {
                    purchaseOrderDetailModel.setIncidentalAmount(BigDecimal.ZERO);
                    purchaseOrderDetailModel.setSumIncidentalAmount(BigDecimal.ZERO);
                }
                // amount3 = +(t.tariffAmount+t.incidentalAmountSum+(t.sumTransactionAmount/t.quantity)).toFixed(2)
                purchaseOrderDetailModel.setCostPrice(purchaseOrderDetailModel.getTariffAmount().add(purchaseOrderDetailModel.getIncidentalAmountSum()).add(purchaseOrderDetailModel.getSumTransactionAmount().divide(purchaseQty,2)));
                //t.sumTariffAmount+t.sumIncidentalAmount+t.sumTransactionAmount
                BigDecimal amount = getValidNumber(purchaseOrderDetailModel.getSumTransactionAmount()).add(getValidNumber(purchaseOrderDetailModel.getSumTariffAmount())).add(getValidNumber(purchaseOrderDetailModel.getSumIncidentalAmount()));
                sumCostPrice = sumCostPrice.add(amount).setScale(2, RoundingMode.HALF_UP);
                //复合商品
                if (purchaseOrderDetailModel.getIsRemovable() == 1) {
                    list.add(purchaseOrderDetailModel);
                }
            }
            for (ErpB2bPurchaseOrderDetailModel erpPurchaseOrderDetailModel : list) {
                sumBox += erpPurchaseOrderDetailModel.getQuantity();
            }
            reportMap.put("sumBox", sumBox);
            reportMap.put("sumBottle", sumBottle);
            reportMap.put("sumOtherAmount", sumOtherAmount);
            reportMap.put("sumLocalAmount", sumLocalAmount);
            reportMap.put("sumSingleTariff", sumSingleTariff);
            reportMap.put("sumTariffAmount", sumTariffAmount);
            reportMap.put("sumTariff", sumTariff);
            reportMap.put("sumSingleIncidental", sumSingleIncidental);
            reportMap.put("sumIncidentalAmount", sumIncidentalAmount);
            reportMap.put("sumIncidental", sumIncidental);
            reportMap.put("sumCostPrice", sumCostPrice);

            reportMap.put("orderList", purchaseOrderDetailModelList);
        }
        return reportMap;
    }

    @Override
    public ErpB2bPurchaseOrderModel getModelById(Long id) {
        ErpB2bPurchaseOrderModel purchaseOrderModel = new ErpB2bPurchaseOrderModel();
        ErpB2bPurchaseOrder purchaseOrder = super.getById(id);
        BeanUtils.copyProperties(purchaseOrder, purchaseOrderModel);
        List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailModelList = baseMapper.getDetailModel(id);
        if (purchaseOrderDetailModelList != null && purchaseOrderDetailModelList.size() > 0) {
            for (ErpB2bPurchaseOrderDetailModel model : purchaseOrderDetailModelList) {
                if (StringUtils.isNotEmpty(model.getSpData())) {
                    model.setSpData(jsonToStr(model.getSpData()));
                }
                BigDecimal purchaseQty = new BigDecimal(model.getQuantity());
                model.setSumPrice(model.getPrice().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                if(model.getTransactionAmount() != null){
                    model.setSumTransactionAmount(model.getTransactionAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
                if(model.getTariffAmount() != null){
                    model.setSumTariffAmount(model.getTariffAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
                if(model.getIncidentalAmount() != null){
                    model.setIncidentalAmountSum(model.getIncidentalAmount().multiply(purchaseQty).multiply(new BigDecimal(model.getPackingQty())).setScale(2, RoundingMode.HALF_UP));
                    model.setSumIncidentalAmount(model.getIncidentalAmountSum().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
                //sumSingleTariff + sumSingleIncidental + item.sumTransactionAmount
                BigDecimal costPrice = getValidNumber(model.getTransactionAmount()).add(getValidNumber(model.getTariffAmount())).add(getValidNumber(model.getIncidentalAmount()));
                model.setCostPrice(costPrice);

            }
        }
        purchaseOrderModel.setPurchaseOrderDetailList(purchaseOrderDetailModelList);
        return purchaseOrderModel;
    }

    private BigDecimal getValidNumber(BigDecimal number) {
        return Optional.ofNullable(number).orElse(BigDecimal.ZERO);
    }



    @Override
    public ErpB2bPurchaseOrderModel getB2bModelById(Long id) {
        ErpB2bPurchaseOrder order = this.getById(id);
        if(order == null){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "内部采购单不存在");
        }
        ErpB2bPurchaseOrderModel purchaseOrderModel = new ErpB2bPurchaseOrderModel();
        BeanUtils.copyProperties(order, purchaseOrderModel);

        //获取对应平台内部销售单的RFID
        ApiResponse<ForeignGetB2bStockOutRfidResponseBody> apiResponse = null;
        try {
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ErpPlatform platform = erpPlatformService.getById(order.getFromPlatformId());
            ForeignGetB2bStockOutRfidRequestBody body = new ForeignGetB2bStockOutRfidRequestBody();
            body.setId(Long.valueOf(order.getPurchaseOrderSn()));
            String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/innerSale/getStockOutRfids", currentPlatform.getId(), platform.getApiKey(), body);
            apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignGetB2bStockOutRfidResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), apiResponse.getHead().getMessage());
            }
        }catch (Exception e){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "获取内部采购单RFID明细失败");
        }

        List<ErpB2bPurchaseOrderDetailModel> detaillList = baseMapper.getDetailModel(id);
        if (detaillList != null && detaillList.size() > 0) {
            for (ErpB2bPurchaseOrderDetailModel model : detaillList) {
                for (B2bOrderDetailRfidModel rfidModel :  apiResponse.getBody().getDetailList()){
                    if((rfidModel.getProductSn()+rfidModel.getSpData()).equals(model.getProductSn()+model.getSpData())){
                        model.setRfidList(rfidModel.getRfidList());
                        break;
                    }
                }
                BigDecimal purchaseQty = new BigDecimal(model.getQuantity());
                model.setSumPrice(model.getPrice().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                if(model.getTransactionAmount() != null){
                    model.setSumTransactionAmount(model.getTransactionAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
                if(model.getTariffAmount() != null){
                    model.setSumTariffAmount(model.getTariffAmount().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
                if(model.getIncidentalAmount() != null){
                    model.setIncidentalAmountSum(model.getIncidentalAmount().multiply(purchaseQty).multiply(new BigDecimal(model.getPackingQty())).setScale(2, RoundingMode.HALF_UP));
                    model.setSumIncidentalAmount(model.getIncidentalAmountSum().multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP));
                }
            }
        }
        purchaseOrderModel.setPurchaseOrderDetailList(detaillList);
        return purchaseOrderModel;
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

    @Override
    public boolean approvePurchaseOrder(ErpB2bPurchaseOrder purchaseOrderModel) {
        boolean result = false;
        try {
            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
            long warehouseID = erpPlatformService.getDefaultWarehouseID(purchaseOrderModel.getWarehouseType());

            ErpInventory inventory;
            List<ErpB2bPurchaseOrderDetail> purchaseOrderDetailModelList = erpB2bPurchaseOrderDetailService.getListById(purchaseOrderModel.getId());
            for (ErpB2bPurchaseOrderDetail erpPurchaseOrderDetailModel : purchaseOrderDetailModelList) {
                inventory = getInventory(warehouseID, erpPurchaseOrderDetailModel.getProductId(), erpPurchaseOrderDetailModel.getSkuStockId());
                if (inventory == null) {
                    inventory = new ErpInventory(warehouseID, erpPurchaseOrderDetailModel.getProductId(), erpPurchaseOrderDetailModel.getSkuStockId(),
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

    @Override
    public Boolean compareAmount(Long purchaseId) {
        //总交易金额
        List<ErpB2bPurchaseOrderDetail> detailList = erpB2bPurchaseOrderDetailService.getListById(purchaseId);
        BigDecimal totalAmount = detailList.stream().map(i ->
                        i.getPrice().multiply(new BigDecimal(i.getPurchaseQuantity())).setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO,BigDecimal::add);
        //已计划付款金额

        List<ErpPurchasePaymentPlan> planList = erpPurchasePaymentPlanService.getListByPurchaseID(purchaseId, 1);
        BigDecimal paymentAmountPlan = planList.stream().map(ErpPurchasePaymentPlan::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalAmount.compareTo(paymentAmountPlan) < 0 ;
    }

    @Override
    public void paymentPurchaseAmount(Long purchaseId, BigDecimal payAmount, BigDecimal exchangeRate_HKD, BigDecimal Amount_HKD) {
        ErpB2bPurchaseOrder erpB2bPurchaseOrder = getById(purchaseId);
        if (erpB2bPurchaseOrder==null){
            throw  new RuntimeException("系统错误，找不到相关数据，请和系统管理员联系！");
        }
        BigDecimal oldAmount=erpB2bPurchaseOrder.getPayedAmount();
        BigDecimal newAmount=oldAmount.add(payAmount);
        BigDecimal exchangeRateHKD;
        if (erpB2bPurchaseOrder.getCurrency().equals(platformCurrency)){
            exchangeRateHKD=BigDecimal.ONE;
        }else{
            exchangeRateHKD=oldAmount.multiply(erpB2bPurchaseOrder.getActualExchangeRate()).add(exchangeRate_HKD.multiply(payAmount));
            exchangeRateHKD=exchangeRateHKD.divide(newAmount,6,RoundingMode.HALF_UP);
        }

        erpB2bPurchaseOrder.setPayedAmount(newAmount);
        erpB2bPurchaseOrder.setActualExchangeRate(exchangeRateHKD);
        erpB2bPurchaseOrder.setPayedAmountHkd(erpB2bPurchaseOrder.getPayedAmountHkd().add(Amount_HKD));
        switch (erpB2bPurchaseOrder.getPayedAmount().compareTo(erpB2bPurchaseOrder.getPayableAmount())){
            case -1:
                erpB2bPurchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.PAYING.getCode());
                break;
            case 0:
                BigDecimal exchange_gl;
                erpB2bPurchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.COMPLETE.getCode());
                if (erpB2bPurchaseOrder.getCurrency().equals(platformCurrency)){
                    exchange_gl=BigDecimal.ZERO;
                }else{
                    exchange_gl=erpB2bPurchaseOrder.getPayedAmountHkd().subtract(erpB2bPurchaseOrder.getPayableAmount().multiply(
                            erpB2bPurchaseOrder.getExchangeRate()).setScale(2,RoundingMode.HALF_UP));
                }
                erpB2bPurchaseOrder.setExchangeGl(exchange_gl);
                break;
            case 1:
                logger.error("已付金不能大于应付金额，PurchaseOrder："+ erpB2bPurchaseOrder);
                throw  new RuntimeException("系统错误，请和系统管理员联系！");
        }
        updateById(erpB2bPurchaseOrder);
    }

    @Override
    public List<ErpB2bPurchaseOrder> getB2bPurchaseList(ErpB2bPurchaseOrderModel erpB2bPurchaseOrder){
        return baseMapper.getB2bPurchaseList(erpB2bPurchaseOrder);
    }
}
