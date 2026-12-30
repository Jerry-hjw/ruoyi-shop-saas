package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.PosWarehouseModel;
import com.ruoyi.pos.model.PosWarehouseSubModel;
import com.ruoyi.pos.model.request.GetWarehouseListRequestBody;
import com.ruoyi.pos.model.request.GetWarehouseProductsAreaItemRequestBody;
import com.ruoyi.pos.model.response.GetWarehouseListResponseBody;
import com.ruoyi.pos.model.response.GetWarehouseProductsAreaItemResponseBody;
import com.ruoyi.pos.tools.PosBaseTools;
import com.ruoyi.pos.tools.PosSynchronizationDataTools;
import com.ruoyi.shop.api.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

import org.apache.commons.lang3.StringUtils;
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
import java.util.ArrayList;
import java.util.List;

/**
 * POS机仓库接口
 *
 * @author haojun.wu
 */
@Api("POS机仓库接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/warehouse")
public class PosWarehouseController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IErpWarehouseService erpWarehouseService;
    private final PosBaseTools posBaseTools;
    private final IErpWarehouseSubService warehouseSubService;
    private final PosSynchronizationDataTools posSynchronizationDataTools;

    /**
     * 获取仓库列表
     */
    @ApiOperation(value = "获取仓库列表", notes = "获取仓库列表，返回：列表（仓库ID、仓库名称）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getWarehouseList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetWarehouseListResponseBody> getWarehouseList(@RequestBody ApiRequest<GetWarehouseListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetWarehouseListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosWarehouseController getWarehouseList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetWarehouseListResponseBody responseBody = new GetWarehouseListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            this.posBaseTools.getLoginUser(request);

            LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
            //  Status：0->停用；1->有效
            lqw.eq(ErpWarehouse::getStatus, 1);
            if (StringUtils.isNotBlank(apiRequest.getBody().getWarehouseType())) {
                String[] warehouseTypeArray = apiRequest.getBody().getWarehouseType().split(",");
                List<Integer> typeList = new ArrayList<>();
                for (String type : warehouseTypeArray) {
                    typeList.add(Integer.valueOf(type));
                }
//                lqw.eq(ErpWarehouse::getType, apiRequest.getBody().getWarehouseType());
                lqw.in(ErpWarehouse::getType, typeList);
            }
            List<ErpWarehouse> warehouseList = this.erpWarehouseService.list(lqw);

            List<PosWarehouseModel> responseModelList = new ArrayList<>();
            PosWarehouseModel responseModel;
            for (ErpWarehouse w : warehouseList) {
                responseModel = new PosWarehouseModel();
                responseModel.setWarehouseId(w.getId());
                responseModel.setWarehouseName(w.getName());
                responseModel.setWarehouseType(w.getType());

                List<ErpWarehouseSub> warehouseSubList = this.warehouseSubService.list(new LambdaQueryWrapper<ErpWarehouseSub>().eq(ErpWarehouseSub::getWarehouseId, w.getId()));
                if (warehouseSubList != null && warehouseSubList.size() > 0) {
                    List<PosWarehouseSubModel> warehouseSubModelList = new ArrayList<>();
                    PosWarehouseSubModel warehouseSubModel;
                    for (ErpWarehouseSub o : warehouseSubList) {
                        warehouseSubModel = new PosWarehouseSubModel();
                        warehouseSubModel.setWarehouseSubId(o.getId());
                        warehouseSubModel.setWarehouseSubName(o.getName());
                        warehouseSubModelList.add(warehouseSubModel);
                    }
                    responseModel.setWarehouseSubModelList(warehouseSubModelList);
                }

                responseModelList.add(responseModel);
            }

            responseBody.setWarehouseModelList(responseModelList);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetWarehouseListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetWarehouseListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosWarehouseController getWarehouseList End---------------");
        }
        return apiResponse;
    }


    @ApiOperation(value = "同步仓库区域列表", notes = "同步仓库区域列表，返回：总条数，区域表数据（区域ID，父仓库ID, 子仓库ID，区域名，父区域ID，sort，更新时间）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getWarehouseProductAreaItemList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetWarehouseProductsAreaItemResponseBody> getWarehouseProductAreaItemList(@RequestBody ApiRequest<GetWarehouseProductsAreaItemRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetWarehouseProductsAreaItemResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosWarehouseController getWarehouseProductAreaItemList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetWarehouseProductsAreaItemResponseBody responseBody = new GetWarehouseProductsAreaItemResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            this.posBaseTools.getLoginUser(request);
            TableDataInfo result = posSynchronizationDataTools.getWarehouseProductAreaList(apiRequest.getBody());
            List<ErpWarehouseProductsAreaItem> list = (List<ErpWarehouseProductsAreaItem>) result.getRows();
            responseBody.setWarehouseProductsAreaItemModels(posSynchronizationDataTools.buildAreaItemModels(list));
            responseBody.setTotalNumber(result.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetWarehouseProductsAreaItemResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetWarehouseProductsAreaItemResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosWarehouseController getWarehouseProductAreaItemList End---------------");
        }
        return apiResponse;
    }

}
