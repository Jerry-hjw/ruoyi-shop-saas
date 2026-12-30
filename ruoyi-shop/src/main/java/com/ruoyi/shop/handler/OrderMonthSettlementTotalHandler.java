package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.enums.CommonIsStatus;
import com.ruoyi.common.enums.ProjectEnum;
import com.ruoyi.common.enums.SystemAccountEnum;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopMonthlySettle;
import com.ruoyi.shop.domain.ShopMonthlySettleDetail;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.ShopMonthlySettlePayTypeModel;
import com.ruoyi.shop.model.ShopOrderModel;
import com.ruoyi.shop.service.IShopMonthlySettleDetailService;
import com.ruoyi.shop.service.IShopMonthlySettleService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class OrderMonthSettlementTotalHandler extends Handler{
    private static Logger log = LoggerFactory.getLogger(OrderMonthSettlementTotalHandler.class);

    private static final List<Integer> projectList = new ArrayList<>(Arrays.asList(ProjectEnum.TRADE_TAX.getCode(), ProjectEnum.POSTAGE.getCode(),
            ProjectEnum.TRADE_TAX_REFUND.getCode(), ProjectEnum.POSTAGE_REFUND.getCode(),
            ProjectEnum.INTEGRATION_DEDUCT.getCode(), ProjectEnum.INTEGRATION_DEDUCT_REFUND.getCode(),
            ProjectEnum.COUPON_DEDUCT.getCode(), ProjectEnum.COUPON_DEDUCT_REFUND.getCode(),
            ProjectEnum.MEMBER_DISCOUNT.getCode(), ProjectEnum.MEMBER_DISCOUNT_REFUND.getCode(),
            ProjectEnum.SHIPPING_COUPON_DEDUCT.getCode(), ProjectEnum.SHIPPING_COUPON_DEDUCT_REFUND.getCode()));

    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderReturnApplyService shopOrderReturnApplyService;
    @Autowired
    private IShopMonthlySettleDetailService shopMonthlySettleDetailService;
    @Autowired
    private IShopMonthlySettleService shopMonthlySettleService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    @Autowired
    private IErpAccountService erpAccountService;

    private ErpAccount platformProfitAccount;

    private ErpAccount collectionAccount;

    public void handle() {
        this.platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
        this.collectionAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
        Date begin = DateUtils.getMonthStartDate();
        Date end = DateUtils.addMinutes(DateUtils.getMonthEndDate(),-1);
        String offset = sysConfigService.getConfigValueByConfigKey("time.offset.month");
        if(StringUtils.isNotEmpty(offset)){
            int offseti = Integer.parseInt(offset);
            begin = DateUtils.addMonths(begin,offseti);
            end = DateUtils.addMinutes(DateUtils.getMonthEndDateByOffset(offseti),-1);
        }
        ShopOrderModel form = new ShopOrderModel();
        form.setStatuss(new Integer[]{OrderStatusEnum.PAYMENTED.getCode(),
                OrderStatusEnum.SHIPPED.getCode(),
                OrderStatusEnum.RECEIVED.getCode(),
                OrderStatusEnum.SUCCESS.getCode(),
                OrderStatusEnum.REFUNDED_MONEY.getCode()});
        form.setBeginTime(begin);
        form.setEndTime(end);
        List<ShopOrderModel> shopOrderList = shopOrderService.getModelList(form);
        List<ShopMonthlySettleDetail> shopDailySettleDetailList = new ArrayList<>();
        ShopMonthlySettlePayTypeModel payModel = this.initShopPayTypeModel("TRADE");
        ShopMonthlySettlePayTypeModel refundModel = this.initShopPayTypeModel("REFUND");
        //线上总金额
        BigDecimal onlineTotalPrice = BigDecimal.ZERO;
        //线上退款金额
        BigDecimal onlineRefundPrice = BigDecimal.ZERO;
        //线下总金额（包括线上到店付款-现金）
        BigDecimal offlineTotalPrice = BigDecimal.ZERO;
        //线下日结金额（包括线上到店付款-现金）
        BigDecimal offlineDayPrice = BigDecimal.ZERO;
        //线下月结金额
        BigDecimal offlineMonthPrice = BigDecimal.ZERO;
        BigDecimal price;
        BigDecimal refundPrice;
        for(ShopOrderModel shopOrder : shopOrderList){
            refundPrice = BigDecimal.ZERO;
            price = shopOrder.getPayAmount() == null ? BigDecimal.ZERO : shopOrder.getPayAmount();
            //如果是线下销售类型和到店支付-现金类型则统计进线下销售中，否则统计进线上销售中
            if(SourceTypeEnum.OFFLINE.getCode().equals(shopOrder.getSourceType()) || IsPayAtTheStoreEnum.Y.getCode().equals(shopOrder.getIsPayAtTheStore())){
                if(OrderStatusEnum.REFUNDED_MONEY.getCode().equals(shopOrder.getStatus())){
                    refundPrice = price;
                }else{
                    offlineTotalPrice = offlineTotalPrice.add(price);
                    //月结支付则只统计在月结里面
                    if(PayTypeEnum.MONTHLY.getCode().equals(shopOrder.getPayType())){
                        offlineMonthPrice = offlineMonthPrice.add(price);
                    }else{
                        offlineDayPrice = offlineDayPrice.add(price);
                    }
                }
            }else{
                onlineTotalPrice = onlineTotalPrice.add(price);
                //如果为已退款则通过订单id过去退款单统计退款金额
                if(shopOrder.getRefundType() != null){
                    ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getByOrderId(shopOrder.getId());
                    onlineRefundPrice = onlineRefundPrice.add(shopOrderReturnApply.getReturnAmount());
                    refundPrice = shopOrderReturnApply.getReturnAmount();
                }
                this.setPayTypePrice(payModel,refundModel,shopOrder,refundPrice);
            }
            shopDailySettleDetailList.add(this.buildSettleDetail(shopOrder,refundPrice));
        }
        ShopMonthlySettle monthlySettle = new ShopMonthlySettle();
        monthlySettle.setSettleSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3));
        monthlySettle.setOfflineMonthlyActualAmount(offlineDayPrice);
        monthlySettle.setOfflineMonthlyReceiveAmount(offlineMonthPrice);
        monthlySettle.setOfflineTradeAmountTotal(offlineTotalPrice);
        monthlySettle.setOnlineTradeAmountTotal(onlineTotalPrice);
        monthlySettle.setOnlineRefundAmountTotal(onlineRefundPrice);
        monthlySettle.setStatus(0);//待审批
        monthlySettle.setSettleTime(end);
        monthlySettle.setSettleBeginTime(form.getBeginTime());
        monthlySettle.setSettleEndTime(form.getEndTime());
        monthlySettle.setCreateTime(new Date());
        List<ShopMonthlySettlePayTypeModel> shopPayTypeModels = new ArrayList<>(2);
        shopPayTypeModels.add(payModel);
        shopPayTypeModels.add(refundModel);
        monthlySettle.setAllPayType(JSONObject.toJSONString(shopPayTypeModels));
        shopMonthlySettleService.save(monthlySettle);
        shopDailySettleDetailList.forEach(shopDailySettleDetail -> shopDailySettleDetail.setMonthlySettleId(monthlySettle.getId()));
        shopMonthlySettleDetailService.saveBatch(shopDailySettleDetailList);
    }

    private ShopMonthlySettlePayTypeModel initShopPayTypeModel(String type) {
        ShopMonthlySettlePayTypeModel payTypeModel = new ShopMonthlySettlePayTypeModel();
        payTypeModel.setBank(BigDecimal.ZERO);
        payTypeModel.setCheque(BigDecimal.ZERO);
        payTypeModel.setEasylink(BigDecimal.ZERO);
        payTypeModel.setType(type);
        return payTypeModel;
    }

    private void setPayTypePrice(ShopMonthlySettlePayTypeModel payModel, ShopMonthlySettlePayTypeModel refundModel, ShopOrderModel model, BigDecimal refundPrice){
        BigDecimal price = model.getPayAmount();
        switch (model.getPayType()){
            case 7:
                payModel.setEasylink(payModel.getEasylink().add(price));
                refundModel.setEasylink(refundModel.getEasylink().add(refundPrice));
                break;
            case 3:
                payModel.setBank(payModel.getBank().add(price));
                refundModel.setBank(refundModel.getBank().add(refundPrice));
                break;
            case 10:
                payModel.setCheque(payModel.getCheque().add(price));
                refundModel.setCheque(refundModel.getCheque().add(refundPrice));
                break;
        }

    }

    private ShopMonthlySettleDetail buildSettleDetail(ShopOrderModel model, BigDecimal refundAmount) {
        ShopMonthlySettleDetail settleDetail = new ShopMonthlySettleDetail();
        settleDetail.setOrderSn(model.getOrderSn());
        settleDetail.setOrderStatus(model.getStatus());
        settleDetail.setProductPriceTotal(model.getTotalAmount());
        settleDetail.setMemberDiscountRate(model.getMemberDiscountAmount());
        settleDetail.setCouponAmount(model.getCouponAmount());
        settleDetail.setIntegrationAmount(model.getIntegrationAmount());
        settleDetail.setPayAmount(model.getPayAmount());
        settleDetail.setReturnAmount(refundAmount);
        settleDetail.setMemberId(model.getMemberId());
        settleDetail.setMemberPhone(model.getMemberPhone());
        settleDetail.setPayType(model.getPayType());
        settleDetail.setMemberUsername(model.getMemberUsername());
        settleDetail.setSourceType(model.getSourceType());
        settleDetail.setOrderCreateTime(model.getCreateTime());
        if(PayTypeEnum.MONTHLY.getCode().equals(model.getPayType())){
            settleDetail.setIsMonthly(CommonIsStatus.Y.getCode());
        }else{
            settleDetail.setIsMonthly(CommonIsStatus.N.getCode());
        }
        settleDetail.setProfit(this.setProfit(model,platformProfitAccount,collectionAccount));
        return settleDetail;
    }

    //计算利润
    public BigDecimal setProfit(ShopOrderModel model,ErpAccount platformProfitAccount,ErpAccount collectionAccount){
        //平台利润户
        ErpAccountChangeHistory form = new ErpAccountChangeHistory();
        form.setAccountId(platformProfitAccount.getId());
        form.setOriginalNo(model.getOrderSn());
        BigDecimal profit = BigDecimal.ZERO;
        List<ErpAccountChangeHistory> erpAccountChangeHistoryList = erpAccountChangeHistoryService.getErpAccountChangeHistoryList(form);
        for(ErpAccountChangeHistory erpAccountChangeHistory:erpAccountChangeHistoryList){
            if(erpAccountChangeHistory.getDepositedAmount() != null){
                profit = profit.add(erpAccountChangeHistory.getDepositedAmount());
            }
            if(erpAccountChangeHistory.getWithdrawalAmount() != null){
                profit = profit.add(erpAccountChangeHistory.getWithdrawalAmount());
            }
        }
        //平台收款户的各种折扣
        form.setAccountId(collectionAccount.getId());
        form.setProjectList(projectList);
        List<ErpAccountChangeHistory> discountList = erpAccountChangeHistoryService.getErpAccountChangeHistoryList(form);
        for(ErpAccountChangeHistory erpAccountChangeHistory:discountList){
            if(erpAccountChangeHistory.getDepositedAmount() != null){
                profit = profit.subtract(erpAccountChangeHistory.getDepositedAmount());
            }
            if(erpAccountChangeHistory.getWithdrawalAmount() != null){
                profit = profit.subtract(erpAccountChangeHistory.getWithdrawalAmount());
            }
        }
        return profit;
    }
}
