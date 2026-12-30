package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcBrandApiTools;
import com.ruoyi.smc.api.tools.SmcCategoryApiTools;
import com.ruoyi.smc.model.request.CategoryListRequestBody;
import com.ruoyi.smc.model.response.CategoryAndBrandListResponseBody;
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

@Api("分类相关接口")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@ApiSort(1)
@RestController
@RequestMapping("/category")
public class SmcCategoryController extends SmcBaseController {

    @Autowired
    private SmcBrandApiTools brandApiTools;
    @Autowired
    private SmcCategoryApiTools categoryApiTools;

    /**
     * 获取品牌、分类列表
     */
    @ApiOperation(value = "获取品牌、分类列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBrandAndCategoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CategoryAndBrandListResponseBody> getBrandAndCategoryList(@RequestBody ApiRequest<CategoryListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CategoryAndBrandListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcCategoryController getBrandAndCategoryList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            categoryApiTools.getLoginUser(request);
            // 3. 检查身份
            CategoryListRequestBody requestBody = apiRequest.getBody();
            categoryApiTools.checkIdentityInfo( true);

            // 4. 设置 responseBody
            CategoryAndBrandListResponseBody body = new CategoryAndBrandListResponseBody();
            body.setBrandList(brandApiTools.getBrands());
            body.setCategoryList(categoryApiTools.getCategoryList());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CategoryAndBrandListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CategoryAndBrandListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcCategoryController getBrandAndCategoryList End---------------");
        }
        return apiResponse;
    }


}
