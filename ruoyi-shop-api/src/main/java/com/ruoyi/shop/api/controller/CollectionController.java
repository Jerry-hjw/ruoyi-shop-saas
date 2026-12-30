package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.common.enums.MemberCollectionType;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.common.enums.ShopSecondkillActivityStatus;
import com.ruoyi.shop.domain.ShopMemberCollection;
import com.ruoyi.shop.model.ShopMemberCollectionModel;
import com.ruoyi.shop.model.api.request.body.*;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.IShopMemberCollectionService;
import com.ruoyi.shop.utils.CommonUtils;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 收藏
 * haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("收藏")
@ApiSort(3)
@RestController
@RequestMapping("/collection")
public class CollectionController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopMemberCollectionService memberCollectionService;

    /**
     * 获取用户收藏列表
     */
    @ApiOperation(value = "获取用户收藏列表", notes = "获取用户收藏列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCollectionList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCollectionListResponseBody> getCollectionList(@RequestBody ApiRequest<GetCollectionListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCollectionListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------CollectionController getCollectionList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCollectionListResponseBody responseBody = new GetCollectionListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 获取用户收藏列表
            Integer franchiseeType = CommonUtils.getFranchiseeType(this.tokenService.getLoginUser(ServletUtils.getRequest()));

            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();
            Integer type = apiRequest.getBody().getType();
            TableDataInfo dataInfo = this.memberCollectionService.getMemberCollectionList(this.getUserId(request), type, pageSize, currentPage);

            List<CollectionModel> h5ModelList = new ArrayList<>();
            CollectionModel h5Model;
            for (ShopMemberCollectionModel model : (List<ShopMemberCollectionModel>) dataInfo.getRows()) {
                h5Model = new CollectionModel();
                h5Model.setCreateTime(model.getCreateTime());
                h5Model.setId(model.getId());
                h5Model.setProductId(model.getProductId());
                h5Model.setType(model.getType());
                h5Model.setWarehouseType(model.getWarehouseType());
                h5Model.setProductName(model.getProductName());
                h5Model.setProductPic(model.getProductPic());
                h5Model.setActivityProductId(model.getActivityProductId());
                h5Model.setSeckillProductId(model.getSeckillProductId());
                h5Model.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());

                if (MemberCollectionType.CHOSEN.getCode().intValue() == model.getType()) {
                    h5Model.setProductPrice(model.getActivityProductPrice());
                } else if (MemberCollectionType.SECOND_KILL.getCode().intValue() == model.getType()) {
                    h5Model.setProductPrice(model.getSeckillProductPrice());
                } else {
                    if (franchiseeType == FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().intValue()) {
                        h5Model.setProductPrice(model.getProductSecAgentPrice());
                    } else if (franchiseeType == FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().intValue()) {
                        h5Model.setProductPrice(model.getProductAgentPrice());
                    } else if (franchiseeType == FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().intValue()) {
                        h5Model.setProductPrice(model.getProductRegionalAgentPrice());
                    } else if (franchiseeType == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
                        h5Model.setProductPrice(model.getProductProvincialAgentPrice());
                    } else {
                        h5Model.setProductPrice(model.getProductPrice());
                    }
                }

                boolean isEffective = false;
                if (ProductPublishStatus.ON_SALE.getCode().intValue() == model.getProductPublishStatus()
                        && DeleteStatus.NOT_DELETE.getCode().intValue() == model.getProductDeleteStatus()
                        && ProductPublishStatus.ON_SALE.getCode().intValue() == model.getWarehousePublishStatus()) {

                    if (MemberCollectionType.NORMAL.getCode().intValue() == model.getType()) {
                        isEffective = true;
                    } else if (MemberCollectionType.CHOSEN.getCode().intValue() == model.getType()) {
                        if (ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(model.getActivityStatus())) {
                            isEffective = true;
                        }
                    } else if (MemberCollectionType.SECOND_KILL.getCode().intValue() == model.getType()) {
                        if (ShopSecondkillActivityStatus.START.getCode().equals(model.getSeckillStatus())
                                && ShopSecondkillActivityStatus.START.getCode().equals(model.getSeckillTimeStatus())) {
                            isEffective = true;
                        }
                    }
                }
                h5Model.setEffective(isEffective);
                h5Model.setIsCollection(model.getIsCollection() == null ? 1 : model.getIsCollection());

                h5ModelList.add(h5Model);
            }

            responseBody.setCollectionModelList(h5ModelList);
            responseBody.setTotal(dataInfo.getTotal());

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCollectionListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCollectionListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CollectionController getCollectionList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取用户收藏商品总数
     */
    @ApiOperation(value = "获取用户收藏商品总数", notes = "获取用户收藏商品总数", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCollectionTotal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCollectionTotalResponseBody> getCollectionTotal(@RequestBody ApiRequest<GetCollectionTotalRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCollectionTotalResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------CollectionController getCollectionTotal Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCollectionTotalResponseBody responseBody = new GetCollectionTotalResponseBody();

            // 1. 获取用户收藏总数
            responseBody.setAllCollectTotal(this.memberCollectionService.countMemberAllCollection(this.getUserId(request)));

            // 2. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCollectionTotalResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCollectionTotalResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CollectionController getCollectionTotal End---------------");
        }

        return apiResponse;
    }

    /**
     * 取消收藏
     */
    @ApiOperation(value = "取消收藏", notes = "取消收藏", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/cancelCollect", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<CancelCollectionResponseBody> cancelCollect(@RequestBody ApiRequest<CancelCollectionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CancelCollectionResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------CollectionController cancelCollect Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CancelCollectionResponseBody responseBody = new CancelCollectionResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String language;
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            // 2. 删除收藏记录
            boolean isAllDeleteSuccess;

            if (apiRequest.getBody().getCollectionIdArray() != null) {
                isAllDeleteSuccess = this.memberCollectionService.deleteCollection(apiRequest.getBody().getCollectionIdArray());
            } else {
                ShopMemberCollection deleteForm = new ShopMemberCollection();
                deleteForm.setId(apiRequest.getBody().getId());
                deleteForm.setMemberId(this.getUserId(request));
                deleteForm.setType(apiRequest.getBody().getType());
                deleteForm.setProductId(apiRequest.getBody().getProductId());
                deleteForm.setWarehouseType(apiRequest.getBody().getWarehouseType());
                deleteForm.setActivityProductId(apiRequest.getBody().getActivityProductId());
                deleteForm.setSeckillProductId(apiRequest.getBody().getSeckillProductId());
                isAllDeleteSuccess = this.memberCollectionService.deleteCollection(deleteForm);
            }

            responseBody.setAllDeleteSuccess(isAllDeleteSuccess);

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CancelCollectionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CancelCollectionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CollectionController cancelCollect End---------------");
        }

        return apiResponse;
    }

    /**
     * 新增收藏
     */
    @ApiOperation(value = "新增收藏", notes = "新增收藏", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addCollect", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<AddCollectionResponseBody> addCollect(@RequestBody ApiRequest<AddCollectionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<AddCollectionResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------CollectionController addCollect Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            AddCollectionResponseBody responseBody = new AddCollectionResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String language;
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            // 2. 新增收藏记录
            ShopMemberCollection memberCollection = new ShopMemberCollection();
            memberCollection.setCreateTime(new Date());
            memberCollection.setMemberId(this.getUserId(request));
            memberCollection.setProductId(apiRequest.getBody().getProductId());
            memberCollection.setType(apiRequest.getBody().getType());
            memberCollection.setWarehouseType(apiRequest.getBody().getWarehouseType());
            memberCollection.setActivityProductId(apiRequest.getBody().getActivityProductId());
            memberCollection.setSeckillProductId(apiRequest.getBody().getSeckillProductId());

            responseBody.setAddSuccess(this.memberCollectionService.save(memberCollection));

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddCollectionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddCollectionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CollectionController addCollect End---------------");
        }

        return apiResponse;
    }

    /**
     * 判斷商品是否已收藏
     */
    @ApiOperation(value = "判斷商品是否已收藏", notes = "判斷商品是否已收藏", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/judgeProductCollection", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<JudgeProductCollectionResponseBody> judgeProductCollection(@RequestBody ApiRequest<JudgeProductCollectionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<JudgeProductCollectionResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------CollectionController judgeProductCollection Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            JudgeProductCollectionResponseBody responseBody = new JudgeProductCollectionResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = super.tokenService.getLoginUser(request);
            if(loginUser == null || loginUser.getShopMemberModel() == null){
                return apiResponse;
            }

            // 2. 新增收藏记录
            LambdaQueryWrapper<ShopMemberCollection> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopMemberCollection::getMemberId, loginUser.getShopMemberModel().getId());

            if (MemberCollectionType.NORMAL.getCode().intValue() == apiRequest.getBody().getType()) {
                lqw.eq(ShopMemberCollection::getProductId, apiRequest.getBody().getProductId());
                lqw.eq(ShopMemberCollection::getWarehouseType, apiRequest.getBody().getWarehouseType());
            } else if (MemberCollectionType.CHOSEN.getCode().intValue() == apiRequest.getBody().getType()) {
                lqw.eq(ShopMemberCollection::getActivityProductId, apiRequest.getBody().getActivityProductId());
            } else if (MemberCollectionType.SECOND_KILL.getCode().intValue() == apiRequest.getBody().getType()) {
                lqw.eq(ShopMemberCollection::getSeckillProductId, apiRequest.getBody().getSeckillProductId());
            }

            ShopMemberCollection memberCollection = this.memberCollectionService.getOne(lqw);

            responseBody.setCollected(memberCollection != null);

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new JudgeProductCollectionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new JudgeProductCollectionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CollectionController judgeProductCollection End---------------");
        }

        return apiResponse;
    }

    private Long getUserId(HttpServletRequest request) {
        LoginUser loginUser = super.tokenService.getLoginUser(request);
        return loginUser.getShopMemberModel().getId();
    }

}
