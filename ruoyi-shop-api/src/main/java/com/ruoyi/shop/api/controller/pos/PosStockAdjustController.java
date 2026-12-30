package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.ErpStockAdjustStatusEnum;
import com.ruoyi.model.StockAdjustModel;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.request.GetHandleStockAdjustRequestBody;
import com.ruoyi.pos.model.request.GetStockAdjustDetailRequestBody;
import com.ruoyi.pos.model.request.GetStockAdjustListRequestBody;
import com.ruoyi.pos.model.response.GetHandleStockAdjustResponseBody;
import com.ruoyi.pos.model.response.GetStockAdjustDetailResponseBody;
import com.ruoyi.pos.model.response.GetStockAdjustListResponseBody;
import com.ruoyi.pos.tools.PosStockAdjustTools;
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
 * POS机调节单接口
 *
 * @author haojun.wu
 */
@Api("POS机调节单接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/stock/adjust")
public class PosStockAdjustController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosStockAdjustTools stockAdjustTools;


    /**
     * 获取调节单列表：（已审批待调节的：按审批时间排序）
     */
    @ApiOperation(value = "调节单列表", notes = "已审批待调节的：按审批时间排序", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockWaitingAdjustList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockAdjustListResponseBody> getStockWaitingAdjustList(@RequestBody ApiRequest<GetStockAdjustListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockAdjustListResponseBody> apiResponse = new ApiResponse<>();

        try {
            logger.info("---------------PosStockAdjustController getStockWaitingAdjustList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockAdjustListResponseBody responseBody = new GetStockAdjustListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2. 设置返回
            ShopTakeDeliveryOperatorModel operatorModel = this.stockAdjustTools.getLoginUser(request);
            TableDataInfo dataInfo = this.stockAdjustTools.getStockAdjustTableDataInfo(apiRequest.getBody(), ErpStockAdjustStatusEnum.WAITING_ADJUST.getCode(), operatorModel);
            this.stockAdjustTools.setStockAdjustListResponse((List<StockAdjustModel>) dataInfo.getRows(), dataInfo.getTotal(), responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockAdjustListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockAdjustListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockAdjustController getStockWaitingAdjustList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取调节记录：（调节成功的：按调节时间排序）
     */
    @ApiOperation(value = "获取调节记录", notes = "调节成功的：按调节时间排序", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockCompletedAdjustList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockAdjustListResponseBody> getStockCompletedAdjustRecord(@RequestBody ApiRequest<GetStockAdjustListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockAdjustListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockAdjustController getStockCompletedAdjustRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockAdjustListResponseBody responseBody = new GetStockAdjustListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2. 设置返回
            ShopTakeDeliveryOperatorModel operatorModel = this.stockAdjustTools.getLoginUser(request);
            TableDataInfo dataInfo = this.stockAdjustTools.getStockAdjustTableDataInfo(apiRequest.getBody(), ErpStockAdjustStatusEnum.COMPLETED.getCode(), operatorModel);
            this.stockAdjustTools.setStockAdjustListResponse((List<StockAdjustModel>) dataInfo.getRows(), dataInfo.getTotal(), responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockAdjustListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockAdjustListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockAdjustController getStockCompletedAdjustRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取调节单详情
     */
    @ApiOperation(value = "调节单详情", notes = "获取调节单详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockAdjustDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockAdjustDetailResponseBody> getStockAdjustDetail(@RequestBody ApiRequest<GetStockAdjustDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockAdjustDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockAdjustController getStockAdjustDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockAdjustDetailResponseBody responseBody = new GetStockAdjustDetailResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2. 设置返回
            ShopTakeDeliveryOperatorModel operatorModel = this.stockAdjustTools.getLoginUser(request);
            this.stockAdjustTools.setStockAdjustDetailResponse(responseBody, apiRequest.getBody().getAdjustId(), operatorModel.getWarehouseId());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockAdjustDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockAdjustDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockAdjustController getStockAdjustDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 调节
     */
    @ApiOperation(value = "调节", notes = "调节", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHandleStockAdjust", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetHandleStockAdjustResponseBody> getHandleStockAdjust(@RequestBody ApiRequest<GetHandleStockAdjustRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetHandleStockAdjustResponseBody> apiResponse = new ApiResponse<>();
        GetHandleStockAdjustResponseBody responseBody = new GetHandleStockAdjustResponseBody();
        try {
            logger.info("---------------PosStockAdjustController getHandleStockAdjust Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 2. 设置返回
            ShopTakeDeliveryOperatorModel operatorModel = this.stockAdjustTools.getLoginUser(request);

            //校验该仓库是否存在盘点中状态的单
            this.stockAdjustTools.isHaveChecking(request);

            this.stockAdjustTools.handleAdjust(apiRequest.getBody(), responseBody, operatorModel);

            // 成功
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), PosApiErrorCode.CODE_0000.getCode(), PosApiErrorCode.CODE_0000.getMessage()));

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetHandleStockAdjustResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockAdjustController getHandleStockAdjust End---------------");
        }
        return apiResponse;
    }

}
