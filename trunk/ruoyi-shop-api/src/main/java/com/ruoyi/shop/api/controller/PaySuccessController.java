package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.model.ShopOrderDetail;
import com.ruoyi.shop.model.api.request.body.GetConfigRequestBody;
import com.ruoyi.shop.model.api.request.body.order.GetOrderListRequestBody;
import com.ruoyi.shop.model.api.response.body.GetConfigResponseBody;
import com.ruoyi.shop.model.api.response.body.order.GetOrderListModel;
import com.ruoyi.shop.model.api.response.body.order.GetOrderListResponseBody;
import com.ruoyi.system.service.ISysConfigService;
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
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/config")
public class PaySuccessController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ISysConfigService sysConfigService;
    /**
     * 获取参数列表信息的api
     */
    @RequestMapping(value = "/getConfig", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetConfigResponseBody> getConfig(@RequestBody ApiRequest<GetConfigRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetConfigResponseBody> apiResponse = new ApiResponse<GetConfigResponseBody>();
        try {
            logger.info("---------------PaySuccessController getConfig Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetConfigResponseBody responseBody = new GetConfigResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if (apiRequest.getBody().getWarehouseType() != null){
                if (apiRequest.getBody().getWarehouseType() == 0){
                    responseBody.setOrderBankAccount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_BANK_ACCOUNT));
                    responseBody.setOrderCompany(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_COMPANY));
                    responseBody.setOrderDeposit(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_DEPOSIT));
                }

                if (apiRequest.getBody().getWarehouseType() == 1){
                    responseBody.setOrderBankAccount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_BANK_ACCOUNT_DOMESTIC));
                    responseBody.setOrderCompany(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_COMPANY_DOMESTIC));
                    responseBody.setOrderDeposit(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_DEPOSIT_DOMESTIC));
                }

                if (apiRequest.getBody().getWarehouseType() == 2){
                    responseBody.setOrderBankAccount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_BANK_ACCOUNT_DOMESTIC_OVERSEAS));
                    responseBody.setOrderCompany(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_COMPANY_DOMESTIC_OVERSEAS));
                    responseBody.setOrderDeposit(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.ORDER_DEPOSIT_DOMESTIC_OVERSEAS));
                }
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetConfigResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetConfigResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PaySuccessController getConfig End---------------");
        }
        return apiResponse;
    }
}
