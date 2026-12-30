package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.enums.CommonIsStatus;
import com.ruoyi.common.enums.SystemAccountEnum;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopDailySettle;
import com.ruoyi.shop.domain.ShopDailySettleDetail;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.model.ShopDailySettlePayTypeModel;
import com.ruoyi.shop.model.ShopOrderModel;
import com.ruoyi.shop.service.IShopDailySettleDetailService;
import com.ruoyi.shop.service.IShopDailySettleService;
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
import java.util.Date;
import java.util.List;

@Component
public class OrderDailySettlementTotalHandler extends Handler{
    private static Logger log = LoggerFactory.getLogger(OrderDailySettlementTotalHandler.class);

    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IShopOrderReturnApplyService shopOrderReturnApplyService;
    @Autowired
    private IShopDailySettleDetailService shopDailySettleDetailService;
    @Autowired
    private IShopDailySettleService shopDailySettleService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private OrderMonthSettlementTotalHandler orderMonthSettlementTotalHandler;
    @Autowired
    private IErpAccountService erpAccountService;

    private ErpAccount platformProfitAccount;

    private ErpAccount collectionAccount;

    public void handle() {
        this.platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
        this.collectionAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_COLLECTION_ACCOUNT.getCode());
        String offset = sysConfigService.getConfigValueByConfigKey("time.offset.day");
        int offseti = -1;
        if(StringUtils.isNotEmpty(offset)){
            offseti = Integer.parseInt(offset);
        }
        Date time = DateUtils.addDays(new Date(), offseti);
        ShopOrderModel form = new ShopOrderModel();
        form.setStatuss(new Integer[]{OrderStatusEnum.PAYMENTED.getCode(),
                OrderStatusEnum.SHIPPED.getCode(),
                OrderStatusEnum.RECEIVED.getCode(),
                OrderStatusEnum.SUCCESS.getCode(),
                OrderStatusEnum.REFUNDED_MONEY.getCode()});
        form.setBeginTime(time);
        form.setEndTime(time);
        List<ShopOrderModel> shopOrderList = shopOrderService.getModelList(form);
        List<ShopDailySettleDetail> shopDailySettleDetailList = new ArrayList<>();
        ShopDailySettlePayTypeModel payModel = this.initShopPayTypeModel("TRADE");
        ShopDailySettlePayTypeModel refundModel = this.initShopPayTypeModel("REFUND");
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
        ShopDailySettle dailySettle = new ShopDailySettle();
        dailySettle.setSettleSn(DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + RandomStringUtils.randomNumeric(3));
        dailySettle.setOfflineDailyActualAmount(offlineDayPrice);
        dailySettle.setOfflineMonthlyReceiveAmount(offlineMonthPrice);
        dailySettle.setOfflineTradeAmountTotal(offlineTotalPrice);
        dailySettle.setOnlineTradeAmountTotal(onlineTotalPrice);
        dailySettle.setOnlineRefundAmountTotal(onlineRefundPrice);
        dailySettle.setStatus(0);//待审批
        dailySettle.setSettleTime(time);
        dailySettle.setCreateTime(new Date());
        List<ShopDailySettlePayTypeModel> shopPayTypeModels = new ArrayList<>(2);
        shopPayTypeModels.add(payModel);
        shopPayTypeModels.add(refundModel);
        dailySettle.setAllPayType(JSONObject.toJSONString(shopPayTypeModels));
        shopDailySettleService.save(dailySettle);
        shopDailySettleDetailList.forEach(shopDailySettleDetail -> {
            shopDailySettleDetail.setDailySettleId(dailySettle.getId());
        });
        shopDailySettleDetailService.saveBatch(shopDailySettleDetailList);
    }

    private ShopDailySettlePayTypeModel initShopPayTypeModel(String type) {
        ShopDailySettlePayTypeModel payTypeModel = new ShopDailySettlePayTypeModel();
        payTypeModel.setBank(BigDecimal.ZERO);
        payTypeModel.setCheque(BigDecimal.ZERO);
        payTypeModel.setEasylink(BigDecimal.ZERO);
        payTypeModel.setWechat(BigDecimal.ZERO);
        payTypeModel.setCash(BigDecimal.ZERO);
        payTypeModel.setType(type);
        return payTypeModel;
    }

    private void setPayTypePrice(ShopDailySettlePayTypeModel payModel,ShopDailySettlePayTypeModel refundModel,ShopOrderModel model,BigDecimal refundPrice){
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
            case 2:
                payModel.setWechat(payModel.getWechat().add(price));
                refundModel.setWechat(refundModel.getWechat().add(refundPrice));
                break;
        }

    }

    private ShopDailySettleDetail buildSettleDetail(ShopOrderModel model, BigDecimal refundAmount) {
        ShopDailySettleDetail settleDetail = new ShopDailySettleDetail();
        settleDetail.setOrderSn(model.getOrderSn());
        settleDetail.setOrderStatus(model.getStatus());
        settleDetail.setProductPriceTotal(model.getTotalAmount());
        settleDetail.setMemberDiscountRate(model.getMemberDiscountAmount());
        settleDetail.setCouponAmount(model.getCouponAmount());
        settleDetail.setIntegrationAmount(model.getIntegrationAmount());
        settleDetail.setPayAmount(model.getPayAmount());
        settleDetail.setReturnAmount(refundAmount);
        settleDetail.setProfit(model.getDistributorProfit());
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
        settleDetail.setProfit(orderMonthSettlementTotalHandler.setProfit(model,platformProfitAccount,collectionAccount));
        return settleDetail;
    }

}
