package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pay.sdk.uepay.util.SignatureUtil;
import com.ruoyi.shop.api.tools.ShopPayTools;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.model.api.request.body.order.*;
import com.ruoyi.shop.model.api.request.body.uepay.GetOpenIdRequestBody;
import com.ruoyi.shop.model.api.request.body.uepay.UePayCallBackRequestBody;
import com.ruoyi.shop.model.api.response.body.uepay.GetOpenIdResponseBody;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("极易付相关接口")
@ApiSort(7)
@RestController
@RequestMapping("/uepay")
public class UePayController extends BaseController{
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IShopOrderService shopOrderService;
    private final PayBackendHandler payBackendHandler;
    private final ShopPayTools shopPayTools;
    private final ISysConfigService sysConfigService;

    @ApiOperation(value = "getOpenId", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/openId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOpenIdResponseBody> getOpenId(@RequestBody ApiRequest<GetOpenIdRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOpenIdResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UePayController getOpenId Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetOpenIdResponseBody responseBody = shopPayTools.getOpenId(apiRequest.getBody(), request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOpenIdResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOpenIdResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UePayController getOpenId End---------------");
        }
        return apiResponse;
    }


    @ApiOperation(value = "uePayCallBack", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/callback", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized String callBack(@RequestBody UePayCallBackRequestBody requestBody, HttpServletRequest request) {
        String result = "success";
        try {
            logger.info("---------------UePayController callBack Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(requestBody));
            //1.验签
            String accessKey = sysConfigService.getConfigValueByConfigKey("uepay.accessKey");
            String sign = SignatureUtil.generateSignature(SignatureUtil.getSignatureMap(requestBody), accessKey);
            logger.info("---------------sign===" + sign);
            if(sign.equals(requestBody.getSign())){
                if ("SUCCESS".equals(requestBody.getTradeState())) {
                    logger.info("---------------UePayController callBack Pay Success-------");
                    ShopOrder shopOrder = shopOrderService.getOneByChannelOrderNo(requestBody.getTranNo());
                    if (shopOrder != null) {
                        shopOrder.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
                        shopOrder.setPayType(PayTypeEnum.UEPAY.getCode());
                        this.payBackendHandler.handle(shopOrder);
                    }
                }else if("REFUNDYES".equals(requestBody.getTradeState())){

                }
            }else {
                logger.info("---------------UePayController callBack 验签失败---------------");
            }
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            result = "error";
        } finally {
            logger.info("---------------UePayController callBack End---------------");
        }
        return result;
    }

}
