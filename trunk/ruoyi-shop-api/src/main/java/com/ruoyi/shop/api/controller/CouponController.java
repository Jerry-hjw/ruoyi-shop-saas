package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopCoupon;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.model.H5ShopCouponModel;
import com.ruoyi.shop.model.ShopCouponModel;
import com.ruoyi.shop.model.api.request.body.GetCouponCountRequestBody;
import com.ruoyi.shop.model.api.request.body.GetCouponListRequestBody;
import com.ruoyi.shop.model.api.request.body.coupon.GetCouponByProductIdRequestBody;
import com.ruoyi.shop.model.api.request.body.coupon.ReceiveCouponRequestBody;
import com.ruoyi.shop.model.api.request.body.coupon.SelectCouponRequestBody;
import com.ruoyi.shop.model.api.response.body.GetCouponCountResponseBody;
import com.ruoyi.shop.model.api.response.body.GetCouponListResponseBody;
import com.ruoyi.shop.model.api.response.body.GetCouponModel;
import com.ruoyi.shop.model.api.response.body.coupon.CouponByProductDetailModel;
import com.ruoyi.shop.model.api.response.body.coupon.GetCouponByProductIdResponseBody;
import com.ruoyi.shop.model.api.response.body.coupon.ReceiveCouponResponseBody;
import com.ruoyi.shop.model.api.response.body.coupon.SelectCouponResponseBody;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import com.ruoyi.shop.service.IShopCouponService;
import com.ruoyi.shop.service.IShopProductService;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.shop.utils.CommonUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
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
 * 优惠券相关接口
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("优惠券相关接口")
@ApiSort(1)
@RestController
@RequestMapping("/coupon")
public class CouponController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IShopCouponService shopCouponService;
    private final IShopCouponHistoryService couponHistoryService;
    private final CouponTools couponTools;
    private final IShopProductService shopProductService;
    private final IShopCouponHistoryService shopCouponHistoryService;
    private final SystemCacheManager systemCacheManager;

    /**
     * 获取优惠券列表接口
     */
    @ApiOperation(value = "获取优惠券列表接口", notes = "通过此接口可获取优惠券列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCouponListResponseBody> getCouponList(@RequestBody ApiRequest<GetCouponListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCouponListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CouponController getCouponList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCouponListResponseBody responseBody = new GetCouponListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 獲取優惠券列表
            Long userId = this.getUserId(request);
            Integer h5CouponStatus = apiRequest.getBody().getH5CouponStatus();
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();

            TableDataInfo rspData = this.couponHistoryService.getCouponTableDataInfo(userId, h5CouponStatus, pageSize, currentPage);

            List<GetCouponModel> responseModelList = new ArrayList<>();
            GetCouponModel responseModel;
            for (H5ShopCouponModel model : (List<H5ShopCouponModel>) rspData.getRows()) {
                responseModel = new GetCouponModel();

                responseModel.setId(model.getCouponId());
                responseModel.setName(model.getCouponName());
                responseModel.setDiscountType(model.getDiscountType());

                if (model.getCouponAmount() != null) {
                    responseModel.setAmount(CommonUtils.formatMoney(model.getCouponAmount().toString()));
                }
                if (model.getCouponMinPoint() != null) {
                    responseModel.setMinPoint(CommonUtils.formatMoney(model.getCouponMinPoint().toString()));
                }
                responseModel.setStartTime(DateFormatUtils.format(model.getStartTime(), "yyyy.MM.dd"));
                responseModel.setEndTime(DateFormatUtils.format(model.getEndTime(), "yyyy.MM.dd"));

                if (CouponTypeEnum.SHIPPING.getCode().intValue() == model.getType()) {
                    responseModel.setType(H5CouponTypeEnum.SHIPPING_LIMIT.getCode());
                } else {
                    if (CouponUseTypeEnum.ALL.getCode().intValue() == model.getUseType()) {
                        responseModel.setType(H5CouponTypeEnum.NO_LIMIT.getCode());
                    } else if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().intValue() == model.getUseType()) {
                        responseModel.setType(H5CouponTypeEnum.CATEGORY_LIMIT.getCode());
                    } else if (CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().intValue() == model.getUseType()) {
                        responseModel.setType(H5CouponTypeEnum.PRODUCT_LIMIT.getCode());
                    } else {
                        responseModel.setType(H5CouponTypeEnum.BRAND_LIMIT.getCode());
                    }
                }

                responseModel.setDetail(this.getDetail(responseModel));
                responseModelList.add(responseModel);
            }

            responseBody.setGetCouponModelList(responseModelList);
            responseBody.setTotal(rspData.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCouponListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCouponListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CouponController getCouponList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取优惠券數
     */
    @ApiOperation(value = "获取优惠券數", notes = "获取优惠券數", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCouponCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCouponCountResponseBody> getCouponCount(@RequestBody ApiRequest<GetCouponCountRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCouponCountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CouponController getCouponCount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCouponCountResponseBody responseBody = new GetCouponCountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 獲取優惠券數
            Integer total = this.couponHistoryService.countMemberCoupon(this.getUserId(request), apiRequest.getBody().getH5CouponStatus());

            responseBody.setTotal(total);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCouponCountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCouponCountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CouponController getCouponCount End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取优惠券數
     */
    @ApiOperation(value = "获取详情中的的优惠券列表", notes = "获取详情中的的优惠券列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCouponByProductId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCouponByProductIdResponseBody> getCouponByProductId(@RequestBody ApiRequest<GetCouponByProductIdRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCouponByProductIdResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CouponController getCouponByProductId Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCouponByProductIdResponseBody responseBody = new GetCouponByProductIdResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            Long memberId = null;
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
                memberId = loginUser.getShopMemberModel().getId();
            }
            //3.处理优惠券逻辑
            responseBody.setCouponByProductDetailModelList(this.getCouponByProductDetailModelList(shopProductService.getById(apiRequest.getBody().getProductId()),memberId,CouponPlatformEnum.APP.getCode()));

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCouponByProductIdResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCouponByProductIdResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CouponController getCouponByProductId End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取优惠券數
     */
    @ApiOperation(value = "领取优惠券", notes = "领取优惠券", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/receiveCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ReceiveCouponResponseBody> receiveCoupon(@RequestBody ApiRequest<ReceiveCouponRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ReceiveCouponResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CouponController receiveCoupon Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ReceiveCouponResponseBody responseBody = new ReceiveCouponResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //3.判断是否已超出领取限制
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            ShopCoupon shopCoupon = shopCouponService.getById(apiRequest.getBody().getId());
            List<ShopCouponHistory> shopCouponHistoryList = shopCouponHistoryService.list(
                    new LambdaQueryWrapper<ShopCouponHistory>()
                            .eq(ShopCouponHistory::getCouponId,apiRequest.getBody().getId())
                            .eq(ShopCouponHistory::getMemberId,shopMemberModel.getId()));
            if(shopCoupon.getCount() <= 0){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该优惠券已被领完"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if(shopCoupon.getPerLimit() <= shopCouponHistoryList.size()){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"该优惠券领取已达上限"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //4.保存进数据库
            shopCouponHistoryService.saveShopCouponHistory(shopMemberModel.getId(),shopCoupon);
            //5.保存商品优惠券使用数量
            shopCouponService.updateByCount(shopCoupon,1L,CouponUpdateType.RECEIVE.getCode());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ReceiveCouponResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ReceiveCouponResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CouponController receiveCoupon End---------------");
        }
        return apiResponse;
    }

    /**
     * 提交订单时获取用户所持有的优惠券列表
     */
    @ApiOperation(value = "提交订单时选择优惠券", notes = "提交订单时选择优惠券", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/selectCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SelectCouponResponseBody> selectCoupon(@RequestBody ApiRequest<SelectCouponRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SelectCouponResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CouponController getCouponByMember Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SelectCouponResponseBody responseBody = new SelectCouponResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            PlaceOrderModel model = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
            if(model == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            this.couponTools.setPlaceOrderByCoupon(apiRequest.getBody().getId(),apiRequest.getBody().getType(),model);
            responseBody.setPlaceOrderModel(model);
            systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()),model);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SelectCouponResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SelectCouponResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CouponController getCouponByMember End---------------");
        }
        return apiResponse;
    }

    private String getDetail(GetCouponModel model) {
        String detail = "";
        ShopCouponModel shopCouponModel = new ShopCouponModel();
        shopCouponModel.setId(model.getId());
        shopCouponModel.setUseType(model.getType());

        String message = couponTools.getDetailMessage(shopCouponModel);
        if (H5CouponTypeEnum.NO_LIMIT.getCode().intValue() == model.getType()) {
            detail = "全场通用。";
        } else if (H5CouponTypeEnum.CATEGORY_LIMIT.getCode().intValue() == model.getType()) {
            if (StringUtils.isNotBlank(message)) {
                detail = "限分类：" + message.substring(1) + "可用。";
            } else {
                detail = "限分类：仅限指定分类可用。";
            }
        } else if (H5CouponTypeEnum.PRODUCT_LIMIT.getCode().intValue() == model.getType()) {
            if (StringUtils.isNotBlank(message)) {
                detail = "限商品：" + message.substring(1) + "可用。";
            } else {
                detail = "限商品：仅限指定商品可用。";
            }
        } else if (H5CouponTypeEnum.BRAND_LIMIT.getCode().intValue() == model.getType()) {
            if (StringUtils.isNotBlank(message)) {
                detail = "限品牌：" + message.substring(1) + "可用。";
            } else {
                detail = "限品牌：仅限指定品牌可用。";
            }
        } else if (H5CouponTypeEnum.SHIPPING_LIMIT.getCode().intValue() == model.getType()) {
            detail = "限运费：仅用于抵扣运费，不设找零。";
        }
        return detail;
    }

    private Long getUserId(HttpServletRequest request) {
        return super.tokenService.getLoginUser(request).getShopMemberModel().getId();
    }

    public List<CouponByProductDetailModel> getCouponByProductDetailModelList(ShopProduct shopProduct, Long memberId, Integer platform){
        List<ShopCouponModel> shopCouponModelList = new ArrayList<>();
        List<ShopCouponHistoryModel> shopCouponHistoryList = shopCouponHistoryService.getUsedCouponHistory(memberId,null);
        //获取通用卷
        shopCouponModelList.addAll(couponTools.addCouponList(shopCouponHistoryList,shopCouponService.getCouponListByUseType(CouponGainType.COMMON.getCode(),platform,CouponUseTypeEnum.ALL.getCode(),null)));
        //获取指定商品券
        shopCouponModelList.addAll(couponTools.addCouponList(shopCouponHistoryList,shopCouponService.getCouponListByUseType(CouponGainType.COMMON.getCode(),platform,CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode(),shopProduct.getId())));
        //获取指定分类券
        shopCouponModelList.addAll(couponTools.addCouponList(shopCouponHistoryList,shopCouponService.getCouponListByUseType(CouponGainType.COMMON.getCode(),platform,CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode(),shopProduct.getProductCategoryId())));
        //获取指定品牌券
        shopCouponModelList.addAll(couponTools.addCouponList(shopCouponHistoryList,shopCouponService.getCouponListByUseType(CouponGainType.COMMON.getCode(),platform,CouponUseTypeEnum.SPECIFIC_BRAND.getCode(),shopProduct.getBrandId())));
        //将实体类转换为apiModel
        return this.shopCouponToCouponByProductDetailModel(shopCouponModelList);
    }

    List<CouponByProductDetailModel> shopCouponToCouponByProductDetailModel(List<ShopCouponModel> shopCouponModelList){
        List<CouponByProductDetailModel> couponByProductDetailModelList = new ArrayList<>();
        CouponByProductDetailModel model;
        for(ShopCouponModel shopCouponModel:shopCouponModelList){
            model = new CouponByProductDetailModel();
            BeanUtils.copyProperties(shopCouponModel,model);
            model.setStartTime(DateFormatUtils.format(shopCouponModel.getStartTime(),"yyyy-MM-dd"));
            model.setEndTime(DateFormatUtils.format(shopCouponModel.getEndTime(),"yyyy-MM-dd"));
            model.setLimitedName(couponTools.setLimitName(shopCouponModel));
            couponByProductDetailModelList.add(model);
        }
        return couponByProductDetailModelList;
    }

}

