package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.ProductDetailRequestBody;
import com.ruoyi.smc.model.request.ProductListRequestBody;
import com.ruoyi.smc.model.request.SearchProductRequestBody;
import com.ruoyi.smc.model.response.ProductDetailResponseBody;
import com.ruoyi.smc.model.response.ProductListResponseBody;
import com.ruoyi.smc.api.tools.SmcProductApiTools;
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

@Api("SMC商品相关接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/product")
public class SmcProductController extends SmcBaseController {

    private final SmcProductApiTools tools;

    /**
     * 获取新品推荐
     */
    @ApiOperation(value = "获取热销商品", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHotProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ProductListResponseBody> getHotProductList(@RequestBody ApiRequest<ProductListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcProductController getHotProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            tools.getLoginUser(request);
            // 3. 检查身份
            ProductListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = tools.checkIdentityInfo( true);

            TableDataInfo table = tools.getHotProductList(requestBody.getCurrentPage(),requestBody.getPageSize(), realUser);

            // 4. 设置 responseBody
            ProductListResponseBody body = new ProductListResponseBody();
            body.setTotal(table.getTotal());
            body.setProductList((List<SmcProductListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcProductController getHotProductList End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取高佣商品
     */
    @ApiOperation(value = "获取高佣商品", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHighCommissionList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ProductListResponseBody> getHighCommissionList(@RequestBody ApiRequest<ProductListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcProductController getHighCommissionList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            tools.getLoginUser(request);
            // 3. 检查身份
            ProductListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = tools.checkIdentityInfo( true);

            TableDataInfo table = tools.getHighCommissionList(requestBody.getCurrentPage(),requestBody.getPageSize(),  realUser);

            // 4. 设置 responseBody
            ProductListResponseBody body = new ProductListResponseBody();
            body.setTotal(table.getTotal());
            body.setProductList((List<SmcProductListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcProductController getHighCommissionList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取商品详情
     */
    @ApiOperation(value = "获取商品详情", notes = "通过此接口可获取商品详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ProductDetailResponseBody> getProductDetail(@RequestBody ApiRequest<ProductDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ProductDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductController getProductDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            tools.getLoginUser(request);
            // 3. 检查身份
            ProductDetailRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = tools.checkIdentityInfo( true);

            ProductDetailResponseBody responseBody = new ProductDetailResponseBody();

            this.tools.setProductDetailResponse(responseBody,requestBody, realUser);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ProductDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ProductDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getProductDetail End---------------");
        }
        return apiResponse;
    }


    /**
     * 商品搜索
     */
    @ApiOperation(value = "搜索商品", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/searchProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ProductListResponseBody> searchProduct(@RequestBody ApiRequest<SearchProductRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcProductController searchProduct Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            tools.getLoginUser(request);
            // 3. 检查身份
            SearchProductRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = tools.checkIdentityInfo( true);

            TableDataInfo table = tools.searchProduct(requestBody.getCurrentPage(),requestBody.getPageSize(),
                    requestBody.getWarehouseType(),requestBody.getSortByComprehensive(),
                    requestBody.getIsSortBySalesDesc(), requestBody.getIsSortByPriceAsc(), requestBody.getIsSortByCreateTimeDesc(),
                    requestBody.getSearchValue(), requestBody.getMinPrice(), requestBody.getMaxPrice(), requestBody.getBrandId(), requestBody.getCategoryId(), realUser);

            // 4. 设置 responseBody
            ProductListResponseBody body = new ProductListResponseBody();
            body.setTotal(table.getTotal());
            body.setProductList((List<SmcProductListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcProductController searchProduct End---------------");
        }
        return apiResponse;
    }

}
