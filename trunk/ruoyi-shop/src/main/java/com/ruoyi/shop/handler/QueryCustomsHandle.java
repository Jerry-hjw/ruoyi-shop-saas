package com.ruoyi.shop.handler;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.pay.sdk.umf.core.UmfApi;
import com.ruoyi.pay.sdk.umf.model.response.CustomsDeclarationResponse;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.ApplyToCustomsEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.UmfDomesticTools;
import com.ruoyi.shop.tools.UmfTokenTools;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 支付报关查询
 */

@Component
public class QueryCustomsHandle {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private UmfApi umfApi;
    @Autowired
    private UmfTokenTools umfTokenTools;
//    @Autowired
//    private UmfDomesticApi umfDomesticApi;
    @Autowired
    private UmfDomesticTools umfDomesticTools;

    public AjaxResult handle(ShopOrder shopOrder){
        AjaxResult ajaxResult = AjaxResult.error("系统异常");
        try {
            if (shopOrder == null) {
                logger.info("apply to customs 该订单信息为空" );
                return AjaxResult.error("该订单不存在");
            }
            logger.info("apply to customs " + shopOrder.getOrderSn());
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());

            // 判断订单状态, 如果不为报关中则不进行查询
            if (!ApplyToCustomsEnum.IN_APPLY_TO_CUSTOMS.getCode().equals(shopOrder.getApplyToCustomsState())) {
                logger.info("apply to customs 该订单状态不为报关中" + shopOrder.getOrderSn());
                return AjaxResult.error("该订单状态不为报关中");
            }
            umfApi.getApplyToCustoms().setUmfToken(umfTokenTools.getUmfToken());
            CustomsDeclarationResponse customsResponse = umfApi.getApplyToCustoms().customsDeclarationQuery(shopOrder.getApplyToCustomsId());
            if (customsResponse.isSuccess()) {
                logger.info("customs success");
                ajaxResult = AjaxResult.success("报关成功");
                shopOrder.setApplyToCustomsState(ApplyToCustomsEnum.APPLY_TO_CUSTOMS_SUCCESS.getCode());
                this.shopOrderService.updateById(shopOrder);
            } else {
                logger.info("customs failed");
                if ("00280044".equals(customsResponse.getRetCode())) {
                    ajaxResult = AjaxResult.error("该订单仍在报关中");
                } else {
                    if ("00280045".equals(customsResponse.getRetCode()) || "00280046".equals(customsResponse.getRetCode())) {
                        ajaxResult = AjaxResult.error("该订单在报关中...");
                    } else {
                        ajaxResult = AjaxResult.error("渠道返回信息: " + customsResponse.getRetMsg());
                    }
                    this.shopOrderService.updateById(shopOrder);
                }
            }
        } catch (Exception e) {
            logger.info(ExceptionUtils.getStackTrace(e));
        } finally {
            CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());

            logger.info("apply to customs ajaxResult" + ajaxResult);
        }
        return ajaxResult;
    }

    /**
     * 查询联动支付国内微信
     * @param shopOrder
     * @return
     */
    public AjaxResult handleUmfDomestic(ShopOrder shopOrder){
        AjaxResult ajaxResult = AjaxResult.error("系统异常");
        if (shopOrder == null) {
            logger.info("query umfDomestic pay 订单信息为空");
            return AjaxResult.error("该订单不存在");
        }
        try {
            logger.info("query umfDomestic pay " + shopOrder.getOrderSn());
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());
            ajaxResult =  umfDomesticTools.query(shopOrder);
            logger.info("query umdDomestic pay " + ajaxResult.toString());
            if (ajaxResult.isSuccess()) {
                ajaxResult = AjaxResult.success("支付成功");
                if (OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
                    shopOrder.setStatus(OrderStatusEnum.PAYMENTED.getCode());
                    this.shopOrderService.updateById(shopOrder);
                }
            }
        } catch (Exception e) {
            logger.info(ExceptionUtils.getStackTrace(e));
        } finally {
            CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + shopOrder.getId());

            logger.info("query umfDomestic pay ajaxResult" + ajaxResult.toString());
        }
        return ajaxResult;
    }


}
