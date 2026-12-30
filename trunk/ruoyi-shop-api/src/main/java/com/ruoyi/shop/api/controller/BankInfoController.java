package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pay.sdk.fas.core.FasApi;
import com.ruoyi.pay.sdk.fas.model.FasVerifyResponse;
import com.ruoyi.shop.model.api.request.body.GetBankCardBinRequestBody;
import com.ruoyi.shop.model.api.request.body.GetBankInfoRequestBody;
import com.ruoyi.shop.model.api.request.body.VerificationBankCardRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.tx.domain.TxBankInfo;
import com.ruoyi.tx.domain.TxUpopCardBinInfo;
import com.ruoyi.tx.service.ITxBankInfoService;
import com.ruoyi.tx.service.ITxUpopCardBinInfoService;
import com.umf.api.payments.enums.BankType;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/bankInfo")
public class BankInfoController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ITxBankInfoService iTxBankInfoService;

    @Autowired
    private ITxUpopCardBinInfoService iTxUpopCardBinInfoService;

    @Autowired
    private FasApi fasApi;

//    @Autowired
//    private UmfTools umfTools;

    /**
     * 获取银行信息列表
     */
    @ApiOperation(value = "获取银行信息列表", notes = "通过此接口可获取银行信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBankInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBankInfoResponseBody> getBankInfo(@RequestBody ApiRequest<GetBankInfoRequestBody> apiRequest) {
        ApiResponse<GetBankInfoResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankInfoController getBankInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetBankInfoResponseBody body = new GetBankInfoResponseBody();
            List<TxBankInfo> txBankInfosD = iTxBankInfoService.getListByBankType(BankType.DEBIT_CARD.toString());
            List<TxBankInfo> txBankInfosC = iTxBankInfoService.getListByBankType(BankType.CREDIT_CARD.toString());
            List<BankInfoModel> bankInfoModelsD = JSON.parseArray(JSON.toJSONString(txBankInfosD),BankInfoModel.class);
            List<BankInfoModel> bankInfoModelsC = JSON.parseArray(JSON.toJSONString(txBankInfosC),BankInfoModel.class);
            body.setBankInfoModelsDebit(bankInfoModelsD);
            body.setBankInfoModelsCredit(bankInfoModelsC);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBankInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBankInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankInfoController getBankInfo End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取银行信息列表
     */
    @ApiOperation(value = "获取银行卡bin", notes = "获取银行卡bin", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBankCardBin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBankCardBinResponseBody> getBankCardBin(@RequestBody ApiRequest<GetBankCardBinRequestBody> apiRequest) {
        ApiResponse<GetBankCardBinResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankInfoController getBankCardBin Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetBankCardBinResponseBody body = new GetBankCardBinResponseBody();
            TxUpopCardBinInfo txUpopCardBinInfo = iTxUpopCardBinInfoService.getTxUpopCardBinInfo(apiRequest.getBody().getBankAccount());
            UpopCardBinInfoModel upopCardBinInfoModel = new UpopCardBinInfoModel();
            if (txUpopCardBinInfo != null){
                BeanUtils.copyProperties(txUpopCardBinInfo,upopCardBinInfoModel);
            }
            body.setUpopCardBinInfoModel(upopCardBinInfoModel);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBankCardBinResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBankCardBinResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankInfoController getBankCardBin End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取银行信息列表
     */
    @ApiOperation(value = "验证银行卡信息", notes = "验证银行卡信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/verificationBankCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<VerificationBankCardResponseBody> verificationBankCard(@RequestBody ApiRequest<VerificationBankCardRequestBody> apiRequest,HttpServletRequest request) {
        ApiResponse<VerificationBankCardResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------BankInfoController verificationBankCard Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            VerificationBankCardResponseBody body = new VerificationBankCardResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            String type;
            Integer cardType = apiRequest.getBody().getCardType();
            if (cardType == 1){
                type = "02";
            }else if (cardType == 3 || cardType == 12){
                type = "11";
            }else if (cardType == 4){
                type = "04";
            }else if (cardType == 8){
                type = "03";
            }else if (cardType == 9){
                type = "05";
            }else if (cardType == 10){
                type = "06";
            }else if (cardType == 11){
                type = "07";
            }else {
                type = "01";
            }
            FasVerifyResponse verificationBankCard = fasApi.trans106ByDifferentCardType(apiRequest.getBody().getUserName(),apiRequest.getBody().getBankCard(),apiRequest.getBody().getIdCard(),type);
            logger.error("type:" +type);
            BeanUtils.copyProperties(verificationBankCard,body);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new VerificationBankCardResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new VerificationBankCardResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BankInfoController verificationBankCard End---------------");
        }
        return apiResponse;
    }
}
