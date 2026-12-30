package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.cms.domain.CmsArticle;
import com.ruoyi.cms.domain.CmsArticleCategory;
import com.ruoyi.cms.service.ICmsArticleCategoryService;
import com.ruoyi.cms.service.ICmsArticleService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.ArticleCategoryStatusEnums;
import com.ruoyi.common.enums.ArticleStatusEnums;
import com.ruoyi.common.enums.ArticleTypeEnums;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.model.api.request.body.*;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.utils.CommonUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 文章（资讯中心）
 * haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("文章（资讯中心）")
@ApiSort(3)
@RestController
@RequestMapping("/article")
public class ArticleController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ICmsArticleCategoryService articleCategoryService;

    private final ICmsArticleService articleService;

    /**
     * 获取文章分类列表
     */
    @ApiOperation(value = "获取文章分类列表", notes = "获取文章分类列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getArticleCategoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetArticleCategoryListResponseBody> getArticleCategoryList(@RequestBody ApiRequest<GetArticleCategoryListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetArticleCategoryListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------ArticleController getArticleCategoryList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetArticleCategoryListResponseBody responseBody = new GetArticleCategoryListResponseBody();

            // 1. 检查参数合法性
//            this.checkParams(apiRequest);

            // 2. 获取文章列表
            LambdaQueryWrapper<CmsArticleCategory> lqw = new LambdaQueryWrapper<>();
            lqw.eq(CmsArticleCategory::getStatus, ArticleCategoryStatusEnums.USING.getCode());
            lqw.orderByAsc(CmsArticleCategory::getOrderNum);
            List<CmsArticleCategory> modelList = this.articleCategoryService.list(lqw);

            List<ArticleCategoryModel> h5ModelList = new ArrayList<>();
            ArticleCategoryModel h5Mode;
            for (CmsArticleCategory model : modelList) {
                h5Mode = new ArticleCategoryModel();
                h5Mode.setCategoryId(model.getId());
                h5Mode.setCategoryName(model.getName());
                h5ModelList.add(h5Mode);
            }

            responseBody.setArticleCategoryModelList(h5ModelList);

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetArticleCategoryListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetArticleCategoryListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ArticleController getArticleCategoryList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取文章列表
     */
    @ApiOperation(value = "获取文章列表", notes = "获取文章列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getArticleList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetArticleListResponseBody> getArticleList(@RequestBody ApiRequest<GetArticleListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetArticleListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------ArticleController getArticleList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetArticleListResponseBody responseBody = new GetArticleListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 设置客户端响应信息
            Long articleCategoryId = apiRequest.getBody().getArticleCategoryId();
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();
            TableDataInfo tableDataInfo = this.articleService.getArticleListByCategoryId(articleCategoryId, currentPage, pageSize);

            List<ArticleModel> h5ModelList = new ArrayList<>();
            ArticleModel h5Model;
            for (CmsArticle model : (List<CmsArticle>) tableDataInfo.getRows()) {
                h5Model = new ArticleModel();
                h5Model.setArticleId(model.getId());
                h5Model.setCreateTime(DateFormatUtils.format(model.getCreateTime(), "yyyy-MM-dd"));
                h5Model.setPicture(model.getPicture());
                h5Model.setTitle(model.getTitle());

                String content = CommonUtils.delHtmlTags(model.getContent());
                content = StringUtils.isBlank(content) ? "" : content.substring(0, Math.min(content.length(), 50));
                h5Model.setContent(content);

                h5ModelList.add(h5Model);
            }

            responseBody.setArticleModelList(h5ModelList);
            responseBody.setTotal(tableDataInfo.getTotal());

            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetArticleListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetArticleListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ArticleController getArticleList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取文章內容
     */
    @ApiOperation(value = "获取文章內容", notes = "获取文章內容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getArticleContent", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetArticleContentResponseBody> getArticleContent(@RequestBody ApiRequest<GetArticleContentRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetArticleContentResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------ArticleController getArticleContent Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetArticleContentResponseBody responseBody = new GetArticleContentResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 设置客户端响应信息
            LambdaQueryWrapper<CmsArticle> lqw = new LambdaQueryWrapper<>();
            lqw.eq(CmsArticle::getStatus, ArticleStatusEnums.ON.getCode());
            lqw.eq(CmsArticle::getId, apiRequest.getBody().getArticleId());
            CmsArticle article = this.articleService.getOne(lqw);

            responseBody.setTitle(article.getTitle());
            responseBody.setType(article.getType());

            if (ArticleTypeEnums.LINK.getCode().intValue() == article.getType()) {
                responseBody.setContent(article.getLink());
            } else if (ArticleTypeEnums.ARTICLE.getCode().intValue() == article.getType()) {
                responseBody.setContent(article.getContent());
            } else {
                responseBody.setContent("未知");
            }

            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetArticleContentResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetArticleContentResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ArticleController getArticleContent End---------------");
        }

        return apiResponse;
    }

}
