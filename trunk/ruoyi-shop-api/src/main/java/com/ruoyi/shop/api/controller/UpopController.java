package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopKycInfo;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.PayHandle;
import com.ruoyi.shop.model.api.request.body.umf.KycModel;
import com.ruoyi.shop.model.api.request.body.upop.PayByUpopRequestBody;
import com.ruoyi.shop.model.api.response.body.upop.PayByUpopResponseBody;
import com.ruoyi.shop.service.IShopKycInfoService;
import com.ruoyi.shop.service.IShopOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("UPOP相关接口")
@ApiSort(7)
@Controller
@RequestMapping("/upop")
public class UpopController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PayHandle payHandle;

    @Autowired
    private IShopOrderService shopOrderService;

    @Autowired
    private SystemCacheManager systemCacheManager;

    @Autowired
    private IShopKycInfoService shopKycInfoService;

    @ResponseBody
    @ApiOperation(value = "银联UPOP银行卡支付页面支付", notes = "银联UPOP银行卡支付页面支付", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/payByUpop", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PayByUpopResponseBody> payByUpop(@RequestBody ApiRequest<PayByUpopRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PayByUpopResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------UpopController payByUpop Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PayByUpopResponseBody responseBody = new PayByUpopResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            ShopOrder shopOrder = null;
            //获取银行卡信息
            KycModel kycModel = systemCacheManager.getCacheObject(CacheKeyConstant.KYC_PAY+memberModel.getId().toString());
            if(kycModel != null && kycModel.getId() != null){
                try {
                    //加锁更新银行卡信息
                    CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + kycModel.getOrderId());
                    // 处理该订单
                    shopOrder = shopOrderService.getById(kycModel.getOrderId());
                    if(!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())){
                        apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单已支付或者已取消"));
                        apiResponse.setBody(responseBody);
                        return apiResponse;
                    }
                    ShopKycInfo shopKycInfo = shopKycInfoService.getById(kycModel.getId());
                    shopOrder.setBankType(shopKycInfo.getBankType());
                    shopOrder.setBankAccount(shopKycInfo.getBankAccount());
                    shopOrder.setShopKycInfoId(shopKycInfo.getId());
                    shopOrderService.updateById(shopOrder);
                } catch (Exception e) {
                    logger.error(ExceptionUtils.getStackTrace(e));
                } finally {
                    CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + kycModel.getOrderId());
                }

            }else{
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"请选择银行卡信息"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //4.调用支付接口，返回自动提交表单
            AjaxResult ajaxResult = payHandle.handle(shopOrder, PayTypeEnum.EASYLINK.getCode(),"", request);
            String html = String.valueOf(ajaxResult.get("msg"));
            if(!ajaxResult.isSuccess() || StringUtils.isEmpty(html)){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),html));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            systemCacheManager.deleteObject(CacheKeyConstant.KYC_PAY+memberModel.getId().toString());
//            shopOrderService.updateById(shopOrder);
            responseBody.setHtml(html);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PayByUpopResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PayByUpopResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------UpopController payByUpop End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/SendSMS",method = RequestMethod.POST)
    @ResponseBody
    public String SendSMS(HttpServletRequest request,String username,String password,String from,String to,String locale,String text){
        System.out.println(JSON.toJSONString(request.getParameterMap()));
        return IdWorker.getIdStr();
    }

    @RequestMapping(value = "/querySMSStatus",method = RequestMethod.POST)
    @ResponseBody
    public String querySMSStatus(HttpServletRequest request){
        System.out.println(JSON.toJSONString(request.getParameterMap()));
        return "Delivered";
    }

}
