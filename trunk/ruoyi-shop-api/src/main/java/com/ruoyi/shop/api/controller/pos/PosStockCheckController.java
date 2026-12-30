package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.erp.common.enums.ErpStockCheckStatusEnum;
import com.ruoyi.model.domain.ErpStockCheck;
import com.ruoyi.erp.form.ErpStockCheckForm;
import com.ruoyi.model.CheckModel;
import com.ruoyi.erp.service.IErpStockCheckService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.PosStockCheckingRfidModel;
import com.ruoyi.pos.model.request.*;
import com.ruoyi.pos.model.response.*;
import com.ruoyi.pos.tools.PosStockCheckTools;
import com.ruoyi.shop.api.controller.BaseController;
import com.ruoyi.erp.handler.StockCheckHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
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
 * POS机盘点单接口
 *
 * @author haojun.wu
 */
@Api("POS机盘点单接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/stock/check")
public class PosStockCheckController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosStockCheckTools stockCheckTools;
    private final IErpStockCheckService erpStockCheckService;
    private final StockCheckHandler stockCheckHandler;

    /**
     * 获取进行中盘点单的所有已盘点RFID
     */
    @ApiOperation(value = "获取进行中盘点单的所有已盘点RFID", notes = "获取进行中盘点单的所有已盘点RFID", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockCheckingRfidList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockCheckingRfidListResponseBody> getStockCheckingRfidList(@RequestBody ApiRequest<GetStockCheckingRfidListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockCheckingRfidListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getStockCheckingRfidList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockCheckingRfidListResponseBody responseBody = new GetStockCheckingRfidListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            this.stockCheckTools.getLoginUser(request);

            // 2. 设置返回
            TableDataInfo dataInfo = this.stockCheckTools.getStockCheckingRfidTableDataInfo(apiRequest.getBody());
            responseBody.setCheckingRfidModelList((List<PosStockCheckingRfidModel>) dataInfo.getRows());
            responseBody.setTotal(dataInfo.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockCheckingRfidListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockCheckingRfidListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockCheckingRfidList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取盘点记录列表（待审核、审核失败、已完成）
     */
    @ApiOperation(value = "盘点记录列表（待审核、审核失败、已完成）", notes = "获取盘点记录列表（待审核、审核失败、已完成）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockCompletedCheckList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockCheckListResponseBody> getStockCompletedCheckList(@RequestBody ApiRequest<GetStockCheckListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockCheckListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getStockCompletedCheckList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockCheckListResponseBody responseBody = new GetStockCheckListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            ShopTakeDeliveryOperatorModel operatorModel = this.stockCheckTools.getLoginUser(request);

            // 2. 设置返回
            TableDataInfo dataInfo = this.stockCheckTools.getStockCheckTableDataInfo(apiRequest.getBody(), operatorModel);
            this.stockCheckTools.setStockCheckListResponse((List<CheckModel>) dataInfo.getRows(), dataInfo.getTotal(), responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockCheckListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockCheckListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockCompletedCheckList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取盘点单详情
     */
    @ApiOperation(value = "盘点单详情", notes = "获取盘点单详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockCheckDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockCheckDetailResponseBody> getStockCheckDetail(@RequestBody ApiRequest<GetStockCheckDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockCheckDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getStockCheckDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockCheckDetailResponseBody responseBody = new GetStockCheckDetailResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            this.stockCheckTools.getLoginUser(request);

            // 2. 设置返回
            ErpStockCheckForm queryForm = new ErpStockCheckForm();
            queryForm.setCheckId(apiRequest.getBody().getCheckId());
            queryForm.setCurrentPage(apiRequest.getBody().getCurrentPage());
            queryForm.setPageSize(apiRequest.getBody().getPageSize());
            this.stockCheckTools.setStockCheckDetailResponse(responseBody, queryForm);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockCheckDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockCheckDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockCheckDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取仓库进行中的盘点单：（判断是否有盘点中的单，有单就返回单，没单就是空）
     */
    @ApiOperation(value = "获取仓库进行中的盘点单", notes = "判断是否有盘点中的单，有单就返回单，没单就是空", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockCheckRecord", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockCheckRecordResponseBody> getStockCheckRecord(@RequestBody ApiRequest<GetStockCheckRecordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockCheckRecordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getStockCheckRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockCheckRecordResponseBody responseBody = new GetStockCheckRecordResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            this.stockCheckTools.getLoginUser(request);

            // 2. 设置返回
            Long warehouseId = apiRequest.getBody().getWarehouseId();
            Long warehouseSubId = apiRequest.getBody().getWarehouseSubId();
            if (warehouseId != null && warehouseSubId != null) {
                // 校验是否待审批
                LambdaQueryWrapper<ErpStockCheck> lqw = new LambdaQueryWrapper<>();
                lqw.eq(ErpStockCheck::getWarehouseId, warehouseId);
                lqw.eq(ErpStockCheck::getWarehouseSubId, warehouseSubId);
                lqw.eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.WAITING_JUDGE.getCode());
                ErpStockCheck stockCheck = this.erpStockCheckService.getOne(lqw);
                if (stockCheck != null) {
                    throw new ApiException(PosApiErrorCode.CODE_2019.getCode(), PosApiErrorCode.CODE_2019.getMessage() + "。仓库ID为：" + warehouseId + "，子仓库ID为：" + warehouseSubId);
                }

                lqw = new LambdaQueryWrapper<>();
                lqw.eq(ErpStockCheck::getWarehouseId, warehouseId);
                lqw.eq(ErpStockCheck::getWarehouseSubId, warehouseSubId);
                lqw.eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.CHECKING.getCode());
                stockCheck = this.erpStockCheckService.getOne(lqw);
                if (stockCheck != null) {
                    responseBody.setCheckId(stockCheck.getId());
                    if (stockCheck.getCheckTime() != null) {
                        responseBody.setCheckBeginTime(DateFormatUtils.format(stockCheck.getCheckTime(), "yyyy-MM-dd HH:mm:ss"));
                    }
                }
            } else {
                throw new ApiException(PosApiErrorCode.CODE_8001.getCode(), PosApiErrorCode.CODE_8001.getMessage());
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockCheckRecordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockCheckRecordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockCheckRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 开始盘点
     */
    @ApiOperation(value = "开始盘点", notes = "根据仓库ID获取盘点单（若已存在则拿现有的，不存在则新建新的盘点单）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockBeginCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<GetStockBeginCheckResponseBody> getStockBeginCheck(@RequestBody ApiRequest<GetStockBeginCheckRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockBeginCheckResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getStockBeginCheck Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetStockBeginCheckResponseBody responseBody = new GetStockBeginCheckResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            ShopTakeDeliveryOperatorModel operatorModel = this.stockCheckTools.getLoginUser(request);

            Long warehouseId = apiRequest.getBody().getWarehouseId();
            Long warehouseSubId = apiRequest.getBody().getWarehouseSubId();
            if (warehouseId != null && warehouseSubId != null) {
                // 1、开始盘点校验
                this.stockCheckTools.beginCheckValidate(warehouseId, warehouseSubId);

                // 2、该仓库ID是否已存在状态为创建的盘点单，若已存在则拿现有的，不存在则新建新的盘点单
                LambdaQueryWrapper<ErpStockCheck> lqw = new LambdaQueryWrapper<>();
                lqw.eq(ErpStockCheck::getWarehouseId, warehouseId);
                lqw.eq(ErpStockCheck::getWarehouseSubId, warehouseSubId);
                lqw.eq(ErpStockCheck::getStatus, ErpStockCheckStatusEnum.CREATED.getCode());
                ErpStockCheck stockCheck = this.erpStockCheckService.getOne(lqw);
                if (stockCheck == null) {
                    stockCheck = this.stockCheckHandler.constructCheckForm(warehouseId, warehouseSubId, "POS机盘点单", operatorModel.getId());
                }
                stockCheck.setStatus(ErpStockCheckStatusEnum.CHECKING.getCode());
                this.erpStockCheckService.updateById(stockCheck);

                // 3、设置返回
                if (stockCheck.getId() != null) {
                    responseBody.setCheckId(stockCheck.getId());
                }
            } else {
                throw new ApiException(PosApiErrorCode.CODE_8001.getCode(), PosApiErrorCode.CODE_8001.getMessage());
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetStockBeginCheckResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetStockBeginCheckResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockBeginCheck End---------------");
        }
        return apiResponse;
    }

    /**
     * 结束盘点
     */
    @ApiOperation(value = "结束盘点", notes = "结束盘点", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockEndCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetStockEndCheckResponseBody> getStockEndCheck(@RequestBody ApiRequest<GetStockEndCheckRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetStockEndCheckResponseBody> apiResponse = new ApiResponse<>();
        GetStockEndCheckResponseBody responseBody = new GetStockEndCheckResponseBody();
        try {
            logger.info("---------------PosStockCheckController getStockEndCheck Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            ShopTakeDeliveryOperatorModel operatorModel = this.stockCheckTools.getLoginUser(request);

            // 2. 设置responseBody
            Long checkId = apiRequest.getBody().getCheckId();
            if (checkId != null) {
                ErpStockCheck stockCheck = this.erpStockCheckService.getById(checkId);
                if (stockCheck == null) {
                    throw new ApiException(PosApiErrorCode.CODE_2002.getCode(), "找不到盘点单（单号为：" + checkId + "）");
                } else {
                    if (stockCheck.getStatus() == ErpStockCheckStatusEnum.CHECKING.getCode().intValue()) {
                        this.stockCheckTools.handleCheckEnd(stockCheck, operatorModel);
                    } else {
                        throw new ApiException(PosApiErrorCode.CODE_2013.getCode(), "该盘点单不在盘点中（盘点单号为：" + checkId + "）");
                    }
                }
            } else {
                throw new ApiException(PosApiErrorCode.CODE_2001.getCode(), PosApiErrorCode.CODE_2001.getMessage());
            }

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
            apiResponse.setBody(new GetStockEndCheckResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getStockEndCheck End---------------");
        }
        return apiResponse;
    }

    /**
     * 更新盘点单
     */
    @ApiOperation(value = "更新盘点单", notes = "更新盘点单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHandleCheckUpdate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetHandleCheckUpdateResponseBody> getHandleCheckUpdate(@RequestBody ApiRequest<GetHandleCheckUpdateRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetHandleCheckUpdateResponseBody> apiResponse = new ApiResponse<>();

        GetHandleCheckUpdateResponseBody responseBody = new GetHandleCheckUpdateResponseBody();
        try {
            logger.info("---------------PosStockCheckController getHandleCheckUpdate Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            this.stockCheckTools.getLoginUser(request);

            // 2. 更新盘点单
            this.stockCheckTools.handleCheckUpdate(apiRequest.getBody(), responseBody);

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
            apiResponse.setBody(new GetHandleCheckUpdateResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getHandleCheckUpdate End---------------");
        }
        return apiResponse;
    }

    /**
     * 根据商品ID获取盘点RFID列表
     */
    @ApiOperation(value = "盘点RFID列表", notes = "根据商品ID获取盘点RFID列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCheckRfidList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCheckRfidListResponseBody> getCheckRfidList(@RequestBody ApiRequest<GetCheckRfidListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCheckRfidListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockCheckController getCheckRfidList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCheckRfidListResponseBody responseBody = new GetCheckRfidListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            this.stockCheckTools.getLoginUser(request);

            // 2. 设置response
            this.stockCheckTools.setCheckRfidListResponse(responseBody, apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCheckRfidListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCheckRfidListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockCheckController getCheckRfidList End---------------");
        }
        return apiResponse;
    }

}
