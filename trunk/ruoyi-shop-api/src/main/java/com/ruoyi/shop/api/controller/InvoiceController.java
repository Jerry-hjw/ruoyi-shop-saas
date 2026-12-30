package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.BillStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.KeyValueModel;
import com.ruoyi.shop.model.api.request.body.EditInvoiceRequestBody;
import com.ruoyi.shop.model.api.request.body.GetInvoiceRequestBody;
import com.ruoyi.shop.model.api.request.body.SaveInvoiceRequestBody;
import com.ruoyi.shop.model.api.response.body.EditInvoiceResponseBody;
import com.ruoyi.shop.model.api.response.body.GetInvoiceResponseBody;
import com.ruoyi.shop.model.api.response.body.SaveInvoiceResponseBody;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopOrderService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/invoice")
public class InvoiceController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopOrderService iShopOrderService;

    @Autowired
    private IShopMemberService shopMemberService;


    @RequestMapping(value = "/saveInvoice",method = RequestMethod.POST)
    public synchronized ApiResponse<SaveInvoiceResponseBody> saveInvoice(@RequestBody ApiRequest<SaveInvoiceRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<SaveInvoiceResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InvoiceController saveInvoice Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveInvoiceResponseBody responseBody = new SaveInvoiceResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            boolean b;
            ShopOrder order = iShopOrderService.getById(apiRequest.getBody().getId());
            if(BillStatusEnum.Y.getCode().equals(order.getBillType())){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该订单已经开票，请勿重复开票"));
                apiResponse.setBody(new SaveInvoiceResponseBody());
                return apiResponse;
            }
            List<Map<String,Object>> billHeader = new ArrayList<>();
            Map<String,Object> billHeaderType = new HashMap<>();
            Map<String,Object> billHeaderContent = new HashMap<>();
            billHeaderType.put("key","抬头类型");
            billHeaderType.put("value",apiRequest.getBody().getBillHeaderType());
            billHeader.add(billHeaderType);
            billHeaderContent.put("key","发票抬头");
            billHeaderContent.put("value",apiRequest.getBody().getBillHeaderContent());
            billHeader.add(billHeaderContent);
            String billHeaderJson = JSON.toJSONString(billHeader);
            order.setBillHeader(billHeaderJson);
            order.setBillType(apiRequest.getBody().getBillType());
            order.setBillReceiverPhone(apiRequest.getBody().getBillReceiverPhone());
            order.setBillReceiverEmail(apiRequest.getBody().getBillReceiverEmail());
            order.setBillTax(apiRequest.getBody().getBillTax());
            order.setBillEnterpriseAddress(apiRequest.getBody().getBillEnterpriseAddress());
            order.setBillEnterpriseTelephone(apiRequest.getBody().getBillEnterpriseTelephone());
            order.setBillDepositBank(apiRequest.getBody().getBillDepositBank());
            order.setBillDepositAccount(apiRequest.getBody().getBillDepositAccount());
            order.setBillTime(new Date());
            b = iShopOrderService.updateById(order);
            responseBody.setSuccess(b);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveInvoiceResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveInvoiceResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InvoiceController saveInvoice End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getInvoice",method = RequestMethod.POST)
    public ApiResponse<GetInvoiceResponseBody> getInvoice(@RequestBody ApiRequest<GetInvoiceRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetInvoiceResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InvoiceController getInvoice Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetInvoiceResponseBody responseBody = new GetInvoiceResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            ShopOrder order = iShopOrderService.getById(apiRequest.getBody().getId());
            responseBody.setId(order.getId());
            responseBody.setBillDepositAccount(order.getBillDepositAccount());
            responseBody.setBillDepositBank(order.getBillDepositBank());
            responseBody.setBillEnterpriseAddress(order.getBillEnterpriseAddress());
            responseBody.setBillEnterpriseTelephone(order.getBillEnterpriseTelephone());
            responseBody.setBillTax(order.getBillTax());
            responseBody.setBillReceiverEmail(order.getBillReceiverEmail());
            responseBody.setBillReceiverPhone(order.getBillReceiverPhone());
            responseBody.setBillType(order.getBillType());
            responseBody.setBillTime(order.getBillTime());
            responseBody.setBillStatus(order.getBillStatus());
            responseBody.setBillContent(order.getBillContent());
            responseBody.setBillRemark(order.getBillRemark());
            String billHeaderJson = order.getBillHeader();
            if (billHeaderJson != null){
                List<KeyValueModel> keyValueModelList = JSON.parseArray(billHeaderJson,KeyValueModel.class);
                for (KeyValueModel keyValueModel : keyValueModelList){
                    String key = keyValueModel.getKey();
                    if ("抬头类型".equals(key)){
                        responseBody.setBillHeaderType(keyValueModel.getValue());
                    }
                    if ("发票抬头".equals(key)){
                        responseBody.setBillHeaderContent(keyValueModel.getValue());
                    }
                }
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetInvoiceResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetInvoiceResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InvoiceController getInvoice End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/editInvoice",method = RequestMethod.POST)
    public synchronized ApiResponse<EditInvoiceResponseBody> editInvoice(@RequestBody ApiRequest<EditInvoiceRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<EditInvoiceResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InvoiceController editInvoice Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            EditInvoiceResponseBody responseBody = new EditInvoiceResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            boolean b;
            ShopOrder order = iShopOrderService.getById(apiRequest.getBody().getId());
            List<Map<String,Object>> billHeader = new ArrayList<>();
            Map<String,Object> billHeaderType = new HashMap<>();
            Map<String,Object> billHeaderContent = new HashMap<>();
            billHeaderType.put("key","抬头类型");
            billHeaderType.put("value",apiRequest.getBody().getBillHeaderType());
            billHeader.add(billHeaderType);
            billHeaderContent.put("key","发票抬头");
            billHeaderContent.put("value",apiRequest.getBody().getBillHeaderContent());
            billHeader.add(billHeaderContent);
            String billHeaderJson = JSON.toJSONString(billHeader);
            order.setBillHeader(billHeaderJson);
            order.setBillType(apiRequest.getBody().getBillType());
            order.setBillReceiverPhone(apiRequest.getBody().getBillReceiverPhone());
            order.setBillReceiverEmail(apiRequest.getBody().getBillReceiverEmail());
            order.setBillTax(apiRequest.getBody().getBillTax());
            order.setBillEnterpriseAddress(apiRequest.getBody().getBillEnterpriseAddress());
            order.setBillEnterpriseTelephone(apiRequest.getBody().getBillEnterpriseTelephone());
            order.setBillDepositBank(apiRequest.getBody().getBillDepositBank());
            order.setBillDepositAccount(apiRequest.getBody().getBillDepositAccount());
            b = iShopOrderService.updateById(order);
            if ("个人".equals(apiRequest.getBody().getBillHeaderType())){
                iShopOrderService.updateShopOrderToNull(apiRequest.getBody().getId());
            }
            responseBody.setSuccess(b);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new EditInvoiceResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new EditInvoiceResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InvoiceController editInvoice End---------------");
        }
        return apiResponse;
    }

}
