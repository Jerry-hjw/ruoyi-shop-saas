package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.StockTransferStatusEnum;
import com.ruoyi.model.StockTransferPosModel;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.PosTransferModel;
import com.ruoyi.pos.model.PosTransferSuccessModel;
import com.ruoyi.pos.model.request.GetTransferDetailRequestBody;
import com.ruoyi.pos.model.request.GetTransferListRequestBody;
import com.ruoyi.pos.model.request.ToTransferRequestBody;
import com.ruoyi.pos.model.response.GetTransferDetailResponseBody;
import com.ruoyi.pos.model.response.GetTransferListResponseBody;
import com.ruoyi.pos.model.response.GetTransferSuccessListResponseBody;
import com.ruoyi.pos.model.response.ToTransferResponseBody;
import com.ruoyi.pos.tools.PosTransferTools;
import com.ruoyi.shop.api.controller.BaseController;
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
import java.util.List;

/**
 * POS机调拨接口
 *
 * @author shikun.pang
 */
@Api("POS机调拨接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/transfer")
public class PosTransferController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosTransferTools posTransferTools;

    /**
     * 获取调拨单列表
     */
    @ApiOperation(value = "获取调拨单列表", notes = "获取调拨单列表，返回：总条数、列表（调拨单号、审批时间（年-月-日 时:分:秒）、调出仓库、调入仓库、商品数量）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getTransferList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetTransferListResponseBody> getTransferList(@RequestBody ApiRequest<GetTransferListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetTransferListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosTransferController getTransferList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetTransferListResponseBody responseBody = new GetTransferListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2.验证token
            ShopTakeDeliveryOperatorModel operatorModel = posTransferTools.getLoginUser(request);

            TableDataInfo result = posTransferTools.query(apiRequest.getBody(), StockTransferStatusEnum.APPROVED.getCode(), operatorModel);
            List<StockTransferPosModel> modelList = (List<StockTransferPosModel>) result.getRows();
            List<PosTransferModel> transferModelList = posTransferTools.buildTransferModelList(modelList);
            responseBody.setTransferModelList(transferModelList);
            responseBody.setTotal(result.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetTransferListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetTransferListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTransferController getTransferList End---------------");
        }
        return apiResponse;
    }

    /**
     * 调拨
     */
    @ApiOperation(value = "调拨", notes = "调拨，返回调拨结果", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/toTransfer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ToTransferResponseBody> toTransfer(@RequestBody ApiRequest<ToTransferRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ToTransferResponseBody> apiResponse = new ApiResponse<>();
        ToTransferResponseBody responseBody = new ToTransferResponseBody();
        try {
            logger.info("---------------PosTransferController toTransfer Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));



            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            //校验token
            ShopTakeDeliveryOperatorModel operatorModel = posTransferTools.getLoginUser(request);

            //校验该仓库是否存在盘点中状态的盘点单
            posTransferTools.isHaveChecking(request);

            posTransferTools.doTransfer(apiRequest.getBody(), responseBody, operatorModel);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ToTransferResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTransferController toTransfer End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取调拨记录（调拨成功）
     */
    @ApiOperation(value = "获取调拨记录（调拨成功）", notes = "获取调拨记录列表，返回：总条数、列表（调拨单号、调拨时间（年-月-日 时:分:秒）、调出仓库、调入仓库、商品数量）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getTransferSuccessList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetTransferSuccessListResponseBody> getTransferSuccessList(@RequestBody ApiRequest<GetTransferListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetTransferSuccessListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosTransferController getTransferSuccessList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetTransferSuccessListResponseBody responseBody = new GetTransferSuccessListResponseBody();

            // 1. 检查参数合法性`
            super.checkParams(apiRequest);

            // 2.验证token
            ShopTakeDeliveryOperatorModel operatorModel = posTransferTools.getLoginUser(request);

            TableDataInfo result = posTransferTools.query(apiRequest.getBody(), StockTransferStatusEnum.COMPLETED.getCode(), operatorModel);
            List<StockTransferPosModel> modelList = (List<StockTransferPosModel>) result.getRows();
            List<PosTransferSuccessModel> transferSuccessModelList = posTransferTools.buildTransferSuccessList(modelList);

            responseBody.setTransferModelList(transferSuccessModelList);
            responseBody.setTotal(result.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetTransferSuccessListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetTransferSuccessListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTransferController getTransferSuccessList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取调拨详情
     */
    @ApiOperation(value = "获取调拨详情", notes = "获取调拨详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getTransferDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetTransferDetailResponseBody> getTransferDetail(@RequestBody ApiRequest<GetTransferDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetTransferDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosTransferController getTransferDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetTransferDetailResponseBody responseBody = new GetTransferDetailResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2.验证token
            posTransferTools.getLoginUser(request);

            posTransferTools.getTransferDetail(apiRequest.getBody(), responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetTransferDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetTransferDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTransferController getTransferDetail End---------------");
        }
        return apiResponse;
    }
}
