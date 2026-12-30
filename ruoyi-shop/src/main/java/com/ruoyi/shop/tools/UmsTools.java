package com.ruoyi.shop.tools;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.pay.sdk.dhjt.core.DhjtBuilder;
import com.ruoyi.pay.sdk.dhjt.model.enums.DhjtMsgTypeEnum;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtRefundQueryRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtRefundRequest;
import com.ruoyi.pay.sdk.dhjt.model.response.DhjtQueryResponse;
import com.ruoyi.pay.sdk.dhjt.model.response.DhjtRefundResponse;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.SourceTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Date;

@Component
public class UmsTools {

    public static final Logger logger = LoggerFactory.getLogger(UmsTools.class);
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;

    public AjaxResult payWx(ShopOrder shopOrder){

        DhjtPayRequest request = new DhjtPayRequest();
        request.setVersion("20191031");
        String msgId = sysConfigService.getConfigValueByConfigKey("dhjt.msgId");
        request.setMsgId(msgId);
        request.setMsgType(DhjtMsgTypeEnum.WX.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        String outOrderId = msgId + shopOrder.getOrderSn() + RandomStringUtils.randomNumeric(7);
        request.setMerOrderId(outOrderId);
        request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId"));
        request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId"));
        request.setInstMid("YUEDANDEFAULT");
        request.setSignType("SM3");

        request.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("dhjt.notifyUrl"));
        request.setTotalAmount(shopOrder.getPayAmount().multiply(new BigDecimal(100)).longValue());

        DhjtBuilder builder = DhjtBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("dhjt.accessKey"));
        logger.info("------------to pay ums wx request" + request);
        String response = builder.build().pay().pay(request, sysConfigService.getConfigValueByConfigKey("dhjt.payUrl"));
        logger.info("------------to pay ums wx response " + response);
        shopOrder.setOutOrderId(outOrderId);
        return AjaxResult.success(response);
    }

    public AjaxResult payYun(ShopOrder shopOrder){

        DhjtPayRequest request = new DhjtPayRequest();
        request.setVersion("20191031");
        String msgId = sysConfigService.getConfigValueByConfigKey("dhjt.msgId");
        request.setMsgId(msgId);
        request.setMsgType(DhjtMsgTypeEnum.YUN.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        String outOrderId = msgId + shopOrder.getOrderSn() + RandomStringUtils.randomNumeric(7);
        request.setMerOrderId(outOrderId);
        boolean isMobile = CommonUtils.JudgeIsMoblie();
        if(isMobile) {
            request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.h5"));
            request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.h5"));
        }else {
            request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.pc"));
            request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.pc"));
        }
        request.setInstMid("H5DEFAULT");
        request.setSignType("SM3");

        request.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("dhjt.notifyUrl"));
        request.setReturnUrl(sysConfigService.getConfigValueByConfigKey("dhjt.returnUrl"));
        request.setTotalAmount(shopOrder.getPayAmount().multiply(new BigDecimal(100)).longValue());

        DhjtBuilder builder = DhjtBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("dhjt.accessKey"));
        logger.info("------------to pay ums h5 request" + request);
        String response = builder.build().pay().pay(request, sysConfigService.getConfigValueByConfigKey("dhjt.payUrl"));
        logger.info("------------to pay ums h5 response " + response);
        shopOrder.setOutOrderId(outOrderId);
        return AjaxResult.success(response);
    }


    public AjaxResult refund(ShopOrder shopOrder, String returnApplyId) {
        ShopOrderReturnApply shopOrderReturnApply = shopOrderRefundApplyService.getById(returnApplyId);

        DhjtRefundRequest request = new DhjtRefundRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.REFUND.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId(shopOrder.getOutOrderId());
        if(shopOrder.getPayType().equals(PayTypeEnum.UMS_DH_WX_PAY.getCode())){
            request.setInstMid("YUEDANDEFAULT");
            request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId"));
            request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId"));
        }else{
            request.setInstMid("H5DEFAULT");
            if(SourceTypeEnum.APP.getCode().equals(shopOrder.getSourceType())){
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.h5"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.h5"));
            }else {
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.pc"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.pc"));
            }
        }
        request.setSignType("SM3");

        request.setBillDate(DateUtils.parseDateToStr("yyyy-MM-dd",shopOrder.getPaymentTime()));
        String msgId = sysConfigService.getConfigValueByConfigKey("dhjt.msgId");
        String refundOrderId = msgId + DateFormatUtils.format(new Date(), "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(7);
        request.setRefundOrderId(refundOrderId);
        BigDecimal refundAmount = BigDecimal.ZERO;
        refundAmount = refundAmount.add(shopOrderReturnApply.getReturnAmount());
        if (shopOrder.getIsReturnFreight() == 1) {
            refundAmount = refundAmount.add(shopOrder.getFreightAmount());
        }
        request.setRefundAmount(refundAmount.multiply(new BigDecimal(100)).longValue());

        shopOrder.setRefundMerReferenceId(refundOrderId);

        DhjtBuilder builder = DhjtBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("dhjt.accessKey"));
        logger.info("------------to refund ums request" + request);
        DhjtRefundResponse response = builder.build().refund().refund(request, sysConfigService.getConfigValueByConfigKey("dhjt.payUrl"));
        logger.info("------------to refund ums response" + response);
        if (response != null){
            if(response.getErrCode().equals("SUCCESS")){
                return AjaxResult.success();
            }else{
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getErrMsg());
            }
        }
        return AjaxResult.error("系统错误");
    }

    public AjaxResult query(ShopOrder shopOrder) {
        DhjtPayQueryRequest request = new DhjtPayQueryRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.QUERY.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId(shopOrder.getOutOrderId());
        if(shopOrder.getPayType().equals(PayTypeEnum.UMS_DH_WX_PAY.getCode())){
            request.setInstMid("YUEDANDEFAULT");
            request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId"));
            request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId"));
        }else{
            request.setInstMid("H5DEFAULT");
            if(SourceTypeEnum.APP.getCode().equals(shopOrder.getSourceType())){
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.h5"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.h5"));
            }else {
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.pc"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.pc"));
            }
        }
        request.setSignType("SM3");

        request.setBillDate(DateUtils.parseDateToStr("yyyy-MM-dd",shopOrder.getPaymentTime()));


        DhjtBuilder builder = DhjtBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("dhjt.accessKey"));
        logger.info("------------to query ums request" + request);
        DhjtQueryResponse response = builder.build().query().query(request, sysConfigService.getConfigValueByConfigKey("dhjt.payUrl"));
        logger.info("------------to query ums response" + response);
        if (response != null){
            if(response.getErrCode().equals("SUCCESS")){
                if(response.getStatus().equals("TRADE_SUCCESS")){
                    return AjaxResult.success();
                }else {
                    return AjaxResult.error("支付失败");
                }
            }else{
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getErrMsg());
            }
        }
        return AjaxResult.error("系统错误");
    }


    public AjaxResult queryRefund(ShopOrder shopOrder) {
        DhjtRefundQueryRequest request = new DhjtRefundQueryRequest();
        request.setVersion("20191031");
        request.setMsgType(DhjtMsgTypeEnum.REFUND_QUERY.getCode());
        request.setRequestTimestamp(DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date()));
        request.setMerOrderId(shopOrder.getOutOrderId());
        if(shopOrder.getPayType().equals(PayTypeEnum.UMS_DH_WX_PAY.getCode())){
            request.setInstMid("YUEDANDEFAULT");
            request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId"));
            request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId"));
        }else{
            request.setInstMid("H5DEFAULT");
            if(SourceTypeEnum.APP.getCode().equals(shopOrder.getSourceType())){
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.h5"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.h5"));
            }else {
                request.setMid(sysConfigService.getConfigValueByConfigKey("dhjt.mId.pc"));
                request.setTid(sysConfigService.getConfigValueByConfigKey("dhjt.tId.pc"));
            }
        }
        request.setSignType("SM3");

        request.setBillDate(DateUtils.parseDateToStr("yyyy-MM-dd",shopOrder.getPaymentTime()));
        request.setRefundOrderId(shopOrder.getRefundMerReferenceId());

        DhjtBuilder builder = DhjtBuilder.newBuilder(sysConfigService.getConfigValueByConfigKey("dhjt.accessKey"));
        logger.info("------------to queryRefund ums request" + request);
        DhjtQueryResponse response = builder.build().query().queryRefund(request, sysConfigService.getConfigValueByConfigKey("dhjt.payUrl"));
        logger.info("------------to queryRefund ums response" + response);
        if (response != null){
            if(response.getErrCode().equals("SUCCESS")){
                if(response.getStatus().equals("TRADE_SUCCESS")){
                    return AjaxResult.success();
                }else if(response.getStatus().equals("PROCESSING")){
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"退款处理中");
                }else {
                    return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,"退款失败");
                }
            }else{
                return AjaxResult.error(Constants.ERROR_MESSAGE_CODE,response.getErrMsg());
            }
        }
        return AjaxResult.error("系统错误");
    }

}
