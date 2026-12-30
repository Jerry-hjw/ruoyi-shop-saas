package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.model.StockInPosModel;
import com.ruoyi.erp.service.IErpB2bOrderService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.PosStockInRecordModel;
import com.ruoyi.pos.model.request.StockInDoStockInRequestBody;
import com.ruoyi.pos.model.request.StockInGetDetailRequestBody;
import com.ruoyi.pos.model.request.StockInGetListRequestBody;
import com.ruoyi.pos.model.response.StockInDoStockInResponseBody;
import com.ruoyi.pos.model.response.StockInGetDetailResponseBody;
import com.ruoyi.pos.model.response.StockInGetListResponseBody;
import com.ruoyi.pos.tools.PosStockInTools;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 入仓单相关 接口
 *
 * @author zhengyu
 */
@Api("StockIn POS接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/stockIn")
public class PosStockInController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosStockInTools posStockInTools;

    private final IErpB2bOrderService erpB2bOrderService;
    /**
     * get stock out list
     */
    @ApiOperation(value = "GET STOCK IN LIST", notes = "GET STOCK IN LIST", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockInGetListResponseBody> getList(@RequestBody ApiRequest<StockInGetListRequestBody> apiRequest) {
        ApiResponse<StockInGetListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockInController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            StockInGetListResponseBody responseBody = new StockInGetListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            TableDataInfo result = posStockInTools.query(apiRequest.getBody());

            List<StockInPosModel> list = (List<StockInPosModel>) result.getRows();
            List<PosStockInRecordModel> responseModelList = new ArrayList<>();
            PosStockInRecordModel model;

            for (StockInPosModel stockIn : list) {
            	model = new PosStockInRecordModel();
            	model.setTitle(stockIn.getTitle());
            	model.setStockInId(stockIn.getStockInId());
            	model.setApproveTime(stockIn.getApproveTime());
            	model.setBillNumber(stockIn.getDeliveryInBillNumber());
            	model.setProductQty(stockIn.getProductQty());
            	model.setType(stockIn.getInType());
            	model.setInTime(stockIn.getInTime());
            	model.setWarehouseSubName(stockIn.getWarehouseSubName());
            	model.setRemark(stockIn.getRemark());
                responseModelList.add(model);
            }

            responseBody.setStockInList(responseModelList);
            responseBody.setTotal(result.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new StockInGetListResponseBody());
            return apiResponse;
        }  finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockInController getTest End---------------");
        }
        return apiResponse;
    }



    /**
     * 进仓
     */
    @ApiOperation(value = "DO STOCK IN", notes = "DO STOCK IN", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/doStockIn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockInDoStockInResponseBody> doStockIn(@RequestBody ApiRequest<StockInDoStockInRequestBody> apiRequest) {
        ApiResponse<StockInDoStockInResponseBody> apiResponse = new ApiResponse<>();
        StockInDoStockInResponseBody responseBody = new StockInDoStockInResponseBody();

        try {
            logger.info("---------------PosStockInController doStockIn Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2.操作进仓单进行完成
            posStockInTools.doStockIn(responseBody,apiRequest.getBody(), ServletUtils.getRequest());


            // 设置客户端响应信息
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), PosApiErrorCode.CODE_0000.getCode(), PosApiErrorCode.CODE_0000.getMessage()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockInController doStockIn End---------------");
        }
        return apiResponse;
    }


    /**
     * 进仓详情
     */
    @ApiOperation(value = "GET DETAIL", notes = "DETAIL", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockInGetDetailResponseBody> getDetail(@RequestBody ApiRequest<StockInGetDetailRequestBody> apiRequest) {
        ApiResponse<StockInGetDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockInController getDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            StockInGetDetailResponseBody responseBody = new StockInGetDetailResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            responseBody = posStockInTools.getDetail(apiRequest.getBody().getStockInId());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new StockInGetDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new StockInGetDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockInController getDetail End---------------");
        }
        return apiResponse;
    }
}
