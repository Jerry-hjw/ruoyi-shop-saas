package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcBankApiTools;
import com.ruoyi.smc.model.SmcBankListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.*;
import com.ruoyi.smc.model.response.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 银行卡相关接口
 *
 * @author
 */
@Api("银行卡相关接口")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@ApiSort(1)
@RestController
@RequestMapping("/bank")
public class SmcBankController extends SmcBaseController {

    private final SmcBankApiTools bankApiTools;

    /**
     * 获取银行卡列表
     */
    @ApiOperation(value = "获取银行卡列表", notes = "获取该会员的银行卡列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBankList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBankListResponseBody> getBankList(@RequestBody ApiRequest<GetBankListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetBankListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController getBankList start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            GetBankListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            GetBankListResponseBody responseBody = new GetBankListResponseBody();
            List<SmcBankListModel> listData = bankApiTools.getBankList(realUser.getId());
            responseBody.setBankListModels(listData);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBankListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBankListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController getBankList End---------------");
        }
        return apiResponse;
    }


    /**
     * 添加银行卡
     */
    @ApiOperation(value = "添加银行卡", notes = "添加银行卡", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addBankCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<AddBankCardResponseBody> addBankCard(@RequestBody ApiRequest<AddBankCardRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<AddBankCardResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController addBankCard start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            AddBankCardRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            AddBankCardResponseBody responseBody = new AddBankCardResponseBody();
            bankApiTools.addBankCard(realUser, requestBody.getAccountName(), requestBody.getIdentityId(), requestBody.getBankName(),
                    requestBody.getAccountNo(), requestBody.getPhone());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddBankCardResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddBankCardResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController addBankCard End---------------");
        }
        return apiResponse;
    }

    /**
     * 编辑银行卡
     */
    @ApiOperation(value = "编辑银行卡", notes = "编辑银行卡", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/editBankCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<EditBankCardResponseBody> editBankCard(@RequestBody ApiRequest<EditBankCardRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<EditBankCardResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCard start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            EditBankCardRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            EditBankCardResponseBody responseBody = new EditBankCardResponseBody();
            bankApiTools.editBankCard(requestBody.getId(), requestBody.getIdentityId(), requestBody.getBankName(),
                    requestBody.getAccountNo(), requestBody.getPhone());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new EditBankCardResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new EditBankCardResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCard End---------------");
        }
        return apiResponse;
    }

    /**
     * 编辑银行卡是否默认
     */
    @ApiOperation(value = "编辑银行卡是否默认", notes = "编辑银行卡是否默认", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/editBankCardIsDefault", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<EditBankCardDefaultResponseBody> editBankCardIsDefault(@RequestBody ApiRequest<EditBankCardDefaultRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<EditBankCardDefaultResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCardIsDefault start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            EditBankCardDefaultRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            EditBankCardDefaultResponseBody responseBody = new EditBankCardDefaultResponseBody();
            bankApiTools.editBankCardIsDefault(realUser.getId(), requestBody.getId(), requestBody.getIsDefault());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new EditBankCardDefaultResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new EditBankCardDefaultResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCardIsDefault End---------------");
        }
        return apiResponse;
    }

    /**
     * 解绑银行卡
     */
    @ApiOperation(value = "解绑银行卡", notes = "解绑银行卡", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/deleteBankCard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<DeleteBankCardResponseBody> deleteBankCard(@RequestBody ApiRequest<DeleteBankCardRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<DeleteBankCardResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCardIsDefault start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            DeleteBankCardRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            DeleteBankCardResponseBody responseBody = new DeleteBankCardResponseBody();
            bankApiTools.deleteBankCard(requestBody.getId());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new DeleteBankCardResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new DeleteBankCardResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController editBankCardIsDefault End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取默认银行卡,没默认的返回第一条银行卡
     */
    @ApiOperation(value = "获取默认银行卡", notes = "获取默认银行卡，没默认的返回第一条银行卡", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDefaultBank", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBankListResponseBody> getDefaultBank(@RequestBody ApiRequest<GetBankListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetBankListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController getDefaultBank start---------------");
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            bankApiTools.getLoginUser(request);
            // 3. 检查身份
            GetBankListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = bankApiTools.checkIdentityInfo( false);
            // 4. 获取数据，设置 responseBody
            GetBankListResponseBody responseBody = new GetBankListResponseBody();
            List<SmcBankListModel> listData = bankApiTools.getDefaultBank( realUser.getId());
            responseBody.setBankListModels(listData);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBankListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBankListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcBankController getDefaultBank End---------------");
        }
        return apiResponse;
    }
}
