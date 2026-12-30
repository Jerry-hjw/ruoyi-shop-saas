package com.ruoyi.shop.handler;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import com.ruoyi.pay.sdk.umf.model.response.CustomsDeclarationResponse;
import com.ruoyi.pay.sdk.umf.model.response.SelfPaymentRefundResponse;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.ApplyToCustomsEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.UmfTokenTools;
import com.ruoyi.shop.tools.UmfTools;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 支付报关
 */

@Component
public class ApplyToCustomsHandle {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private UmfTools umfTools;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private UmfApi umfApi;
    @Autowired
    private UmfTokenTools umfTokenTools;

    public AjaxResult handle(ShopOrder shopOrder){
        try {
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            // 判断是否在报关中或者已报关
            boolean isApplyToCustoms = ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode().equals(shopOrder.getApplyToCustomsState())
                    || ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode().equals(shopOrder.getApplyToCustomsState());
            if (isApplyToCustoms) {
                return AjaxResult.error("订单已报关");
            }
            // 如果非保税仓商品，则不能报关
            if (!WarehouseTypeEnum.BONDED.getCode().equals(shopOrder.getWarehouseType())) {
                return AjaxResult.error("非保税仓商品，不能报关");
            }

            if(!PayTypeEnum.UMF_WX_PUBLIC.getCode().equals(shopOrder.getPayType())
                    && !PayTypeEnum.UMF_DESK.getCode().equals(shopOrder.getPayType())
                    && !PayTypeEnum.UMF_BANK_CARD.getCode().equals(shopOrder.getPayType())){
                return AjaxResult.error("不是联动支付的商品，不能报关");
            }

            // 联动支付报关
            if (!shopOrder.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())
                    && !shopOrder.getStatus().equals(OrderStatusEnum.SUCCESS.getCode())
                    && !shopOrder.getStatus().equals(OrderStatusEnum.RECEIVED.getCode())
                    && !shopOrder.getStatus().equals(OrderStatusEnum.SHIPPED.getCode())) {
                return AjaxResult.error("该订单不满足报关的条件!");
            }
            umfApi.getQueries().setUmfToken(umfTokenTools.getUmfToken());
            // 查询 payment
            SelfPaymentRefundResponse selfPaymentRefundResponse = umfApi.getQueries().selfPaymentRefund(shopOrder.getOutOrderId());
            if (!selfPaymentRefundResponse.isSuccess()) {
                return AjaxResult.error("渠道支付报关失败: " + selfPaymentRefundResponse.getRetMsg());
            }
            // 报关
            CustomsDeclarationResponse customsDeclarationResponse = this.umfTools.applyToCustoms(selfPaymentRefundResponse, shopOrder);
            if (!customsDeclarationResponse.isSuccess()) {
                // 已报关, 查询报关状态
                if (UmfRetCodeEnum.CODE_00280033.getCode().equals(customsDeclarationResponse.getMeta().getRetCode())) {
                    shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
                    shopOrder.setApplyToCustomsResponseMessage(customsDeclarationResponse.getRetMsg());
                    this.shopOrderService.updateById(shopOrder);
                    return AjaxResult.error("该订单报关中");
                }
                return  AjaxResult.error("渠道支付报关失败: " + customsDeclarationResponse.getRetMsg());
            }
            // 改成报关中
            shopOrder.setApplyToCustomsId(customsDeclarationResponse.getCustomsDeclarations()[0].getId());
            shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode());
            shopOrder.setApplyToCustomsResponseMessage(customsDeclarationResponse.getOriginResponse());
            shopOrder.setChannelOrderNo(customsDeclarationResponse.getCustomsDeclarations()[0].getSubOrder().getSubCustomsTrace());
            this.shopOrderService.updateById(shopOrder);
        } catch (Exception e) {
            logger.info(ExceptionUtils.getStackTrace(e));
        } finally {
            CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
        }
        return AjaxResult.success();
    }


}
