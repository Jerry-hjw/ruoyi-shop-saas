package com.ruoyi.shop.api.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.domain.ShopPayTypeStatus;
import com.ruoyi.shop.handler.CancelOrderHandler;
import com.ruoyi.shop.handler.KuaidiHandler;
import com.ruoyi.shop.model.ShopOrderDetail;
import com.ruoyi.shop.model.api.request.body.order.*;
import com.ruoyi.shop.model.api.response.body.order.*;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.CouponTools;
import com.ruoyi.shop.tools.SendEmailTools;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class ShopOrderApiTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopCartItemService shopCartItemService;

    @Autowired
    private IShopOrderService shopOrderService;

    @Autowired
    private IShopOrderItemService shopOrderItemService;

    @Autowired
    private IShopActivitySkuService shopActivitySkuService;

    @Autowired
    private IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;

    @Autowired
    private IShopActivityService shopActivityService;

    @Autowired
    private IShopOrderReturnApplyService shopOrderReturnApplyService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private CancelOrderHandler cancelOrderHandler;

    @Autowired
    private IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;

    @Autowired
    private CouponTools couponTools;

    @Autowired
    private KuaidiHandler kuaidiHandler;

    @Autowired
    private SendEmailTools sendEmailTools;

    @Autowired
    private IShopOrderDeliveryService shopOrderDeliveryService;

    /**
     * 获取订单列表信息的api
     */
    public void handleGetOrderList(GetOrderListResponseBody responseBody, GetOrderListRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetOrderList(requestBody);
        //3. 处理返回数据
        this.setGetOrderListResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkGetOrderList(GetOrderListRequestBody requestBody) {

    }

    public void setGetOrderListResponseBody(GetOrderListResponseBody responseBody, GetOrderListRequestBody requestBody, ShopMemberModel shopMemberModel) {
        List<ShopOrderDetail> shopOrderDetailList;
        Integer totalCount;
        if (requestBody.getSearchValue() != null && requestBody.getSearchValue().trim() != "") {
            shopOrderDetailList = shopOrderService.getListBySearchValue(shopMemberModel.getId(),requestBody.getSearchValue(),requestBody.getPageSize(), requestBody.getCurrentPage());
            totalCount = shopOrderService.getTotalCountBySearchValue(shopMemberModel.getId(),requestBody.getSearchValue());
        }else {
            shopOrderDetailList = shopOrderService.getListByUserAndStatus(shopMemberModel.getId(), requestBody.getStatus(), requestBody.getPageSize(), requestBody.getCurrentPage());
            totalCount = shopOrderService.getTotalCountByUserAndStatus(shopMemberModel.getId(), requestBody.getStatus());
        }

        //4.将数据转化为返回的models
        List<GetOrderListModel> getOrderListModels = getOrderListModels(shopOrderDetailList);
        responseBody.setGetOrderListModels(getOrderListModels);
        responseBody.setTotalCount(totalCount);
    }

    //将订单详情list转为response所用的model
    public List<GetOrderListModel> getOrderListModels(List<ShopOrderDetail> shopOrderDetailList) {
        List<GetOrderListModel> getOrderListModels = new ArrayList<GetOrderListModel>();
        GetOrderListModel getOrderListModel;
        GetOrderListProductModel getOrderListProductModel;
        List<GetOrderListProductModel> getOrderListProductModels;
        for (ShopOrderDetail shopOrderDetail : shopOrderDetailList) {
            getOrderListModel = new GetOrderListModel();
            getOrderListModel.setId(shopOrderDetail.getId());
            getOrderListModel.setCreateTime(DateFormatUtils.format(shopOrderDetail.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            getOrderListModel.setPayAmount(String.valueOf(shopOrderDetail.getPayAmount()));
            getOrderListModel.setStatus(shopOrderDetail.getStatus());
            getOrderListModel.setRefundType(shopOrderDetail.getRefundType());
            getOrderListModel.setCommentStatus(shopOrderDetail.getCommentStatus());
            getOrderListModel.setPayType(shopOrderDetail.getPayType());
            getOrderListModel.setRemittanceOrderNo(shopOrderDetail.getRemittanceOrderNo());
            getOrderListModel.setWarehouseType(shopOrderDetail.getWarehouseType());
            getOrderListModel.setBillType(shopOrderDetail.getBillType());
            getOrderListModel.setSignStatus(shopOrderDetail.getSignStatus());
            getOrderListModel.setShopTakeDeliveryMaxId(shopOrderDetail.getShopTakeDeliveryMaxId());
            getOrderListModel.setRefundStatus(shopOrderDetail.getRefundStatus());
            getOrderListModel.setRemittanceBankAccount(shopOrderDetail.getRemittanceBankAccount());
            Long count = 0L;
            getOrderListProductModels = new ArrayList<GetOrderListProductModel>();
            //商品实体类转model
            for (ShopOrderItemModel shopOrderItem : shopOrderDetail.getOrderItemModelList()) {
                getOrderListProductModel = new GetOrderListProductModel();
                getOrderListProductModel.setProductId(shopOrderItem.getProductId());
                getOrderListProductModel.setActivityType(shopOrderItem.getActivityType());
                getOrderListProductModel.setCount(shopOrderItem.getProductQuantity());
                count = shopOrderItem.getProductQuantity() + count;
                getOrderListProductModel.setName(shopOrderItem.getProductName());
                getOrderListProductModel.setPic(shopOrderItem.getProductPic());
                getOrderListProductModel.setPrice(shopOrderItem.getProductPrice());
                getOrderListProductModel.setSpData(shopOrderItem.getProductAttr());
                getOrderListProductModel.setRefundCount(shopOrderItem.getRefundCount());
                //用来判断是否存在退货单
                if(shopOrderItem.getShopPortionReturnProductId() != null){
                    getOrderListProductModel.setShopPortionReturnProductId(shopOrderItem.getShopPortionReturnProductId());
                }
                //当该商品为多规格时给商品名称添加规格名称
                if (StringUtils.isNotEmpty(shopOrderItem.getProductAttr())) {
                    getOrderListProductModel.setName(shopOrderItem.getProductName() + "\t" + spDataName(shopOrderItem.getProductAttr()));
                }

                if (shopOrderItem.getActivityProductId() != null) {
                    getOrderListProductModel.setActivityProductId(shopOrderItem.getActivityProductId());
                }
                if (shopOrderItem.getSeckillProductId() != null) {
                    getOrderListProductModel.setSeckillProductId(shopOrderItem.getSeckillProductId());
                }
                getOrderListProductModels.add(getOrderListProductModel);
            }
            getOrderListModel.setTotalCount(count);
            getOrderListModel.setGetOrderListProductModels(getOrderListProductModels);
            Date orderTime = shopOrderDetail.getReceiveTime();
            int day = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode()));
            if(WarehouseTypeEnum.OVERSEAS.getCode().equals(shopOrderDetail.getWarehouseType())){
                orderTime = shopOrderDetail.getPaymentTime();
                day = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.OVERSEAS_COMPLETE.getCode()));
            }
            if (orderTime != null) {
                Calendar time = Calendar.getInstance();
                time.setTime(orderTime);
                time.add(Calendar.DATE, day);
                Date date = time.getTime();
                if (date.compareTo(new Date()) < 0) {
                    getOrderListModel.setTimeOut(true);
                }
            }
            getOrderListModel.setRefund(true);
//            Integer refundCount = 0;
            if (shopOrderDetail.getRefundType() != null) {
                List<ShopOrderReturnApply> shopOrderReturnApplies = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                        .eq(ShopOrderReturnApply::getOrderId, shopOrderDetail.getId())
                        .ne(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_REJECT.getCode()));
                if (shopOrderReturnApplies.size() > 0) {
                    getOrderListModel.setRefund(false);
                    /*for (ShopOrderReturnApply returnApply : shopOrderReturnApplies) {
                        refundCount += shopPortionReturnProductService.getRefundCount(returnApply.getId());
                    }*/
                }
            }

            /*List<ShopTakeDeliveryRecord> recordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ShopTakeDeliveryRecord>()
                    .eq(ShopTakeDeliveryRecord :: getOrderId, shopOrderDetail.getId())
                    .eq(ShopTakeDeliveryRecord :: getStatus, TakeDeliveryStatusEnums.WRITTEN_OFF.getCode()));
            if (recordList != null && recordList.size() > 0) {
                getOrderListModel.setPickUp(true);
            }*/

            /*Integer buyCount = shopOrderItemService.getBuyCount(shopOrderDetail.getId());
            Integer takeCount = shopTakeDeliveryItemService.getCount(shopOrderDetail.getId());

            if (buyCount.equals((takeCount == null ? 0 : takeCount) + refundCount)) {
                getOrderListModel.setPickUp(true);
            }*/

            getOrderListModels.add(getOrderListModel);
        }
        return getOrderListModels;
    }

    /**
     * 获取订单详情的api
     */
    public void handleGetOrderDetail(GetOrderDetailResponseBody responseBody, GetOrderDetailRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetOrderDetail(requestBody);
        //3. 处理返回数据
        this.setGetOrderDetailResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkGetOrderDetail(GetOrderDetailRequestBody requestBody) {

    }

    public void setGetOrderDetailResponseBody(GetOrderDetailResponseBody responseBody, GetOrderDetailRequestBody requestBody, ShopMemberModel shopMemberModel) {
        ShopOrderDetail shopOrderDetail = shopOrderService.detailByApp(Long.parseLong(requestBody.getId()));
        if(!shopOrderDetail.getMemberId().equals(shopMemberModel.getId())){
            logger.info("该订单不属于该用户");
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单不属于该用户");
        }
        GetOrderListModel getOrderListModel = getOrderListModel(shopOrderDetail);
        //4.将responseBody赋值
        setOrderDetail(responseBody, shopOrderDetail, getOrderListModel);
    }

    public GetOrderListModel getOrderListModel(ShopOrderDetail shopOrderDetail) {
        GetOrderListModel getOrderListModel = new GetOrderListModel();
        GetOrderListProductModel getOrderListProductModel;
        List<GetOrderListProductModel> getOrderListProductModels = new ArrayList<GetOrderListProductModel>();
        Long count = 0L;
        for (ShopOrderItemModel shopOrderItem : shopOrderDetail.getOrderItemModelList()) {
            getOrderListProductModel = new GetOrderListProductModel();
            getOrderListProductModel.setCount(shopOrderItem.getProductQuantity());
            count = shopOrderItem.getProductQuantity() + count;
            getOrderListProductModel.setName(shopOrderItem.getProductName());
            getOrderListProductModel.setPic(shopOrderItem.getProductPic());
            getOrderListProductModel.setPrice(shopOrderItem.getProductPrice());
            getOrderListProductModel.setSpData(shopOrderItem.getProductAttr());
            getOrderListProductModel.setSpDataFormat(jsonFormat(shopOrderItem.getProductAttr()));
            getOrderListProductModel.setProductId(shopOrderItem.getProductId());
            getOrderListProductModel.setRefundCount(shopOrderItem.getRefundCount());
            getOrderListProductModel.setProductId(shopOrderItem.getProductId());
            getOrderListProductModel.setActivityType(shopOrderItem.getActivityType());
            if (shopOrderItem.getActivityProductId() != null) {
                getOrderListProductModel.setActivityProductId(shopOrderItem.getActivityProductId());
            }
            if (shopOrderItem.getSeckillProductId() != null) {
                getOrderListProductModel.setSeckillProductId(shopOrderItem.getSeckillProductId());
            }
            getOrderListProductModels.add(getOrderListProductModel);
        }
        if(shopOrderDetail.getOrderReturnApplyList() != null && shopOrderDetail.getOrderReturnApplyList().size()>0){
            getOrderListModel.setRefundStatus(shopOrderDetail.getOrderReturnApplyList().get(0).getStatus());
        }
        getOrderListModel.setTotalCount(count);
        getOrderListModel.setBillType(shopOrderDetail.getBillType());
        getOrderListModel.setGetOrderListProductModels(getOrderListProductModels);
        return getOrderListModel;
    }

    public void setOrderDetail(GetOrderDetailResponseBody responseBody, ShopOrderDetail shopOrderDetail, GetOrderListModel getOrderListModel) {
        responseBody.setId(shopOrderDetail.getId());
        responseBody.setCreateTime(DateFormatUtils.format(shopOrderDetail.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
        if(shopOrderDetail.getPaymentTime() != null){
            responseBody.setPaymentTime(DateFormatUtils.format(shopOrderDetail.getPaymentTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        responseBody.setPayAmount(shopOrderDetail.getPayAmount());
        responseBody.setStatus(shopOrderDetail.getStatus());
        responseBody.setTotalCount(getOrderListModel.getTotalCount());
        responseBody.setGetOrderListProductModels(getOrderListModel.getGetOrderListProductModels());
        responseBody.setTotalAmount(shopOrderDetail.getTotalAmount());
        responseBody.setCouponAmount(shopOrderDetail.getCouponAmount());
        responseBody.setMemberDiscountAmount(shopOrderDetail.getMemberDiscountAmount());
        responseBody.setShippingCouponAmount(shopOrderDetail.getShippingCouponAmount());
        responseBody.setPromotionAmount(shopOrderDetail.getPromotionAmount());
        responseBody.setIntegrationAmount(shopOrderDetail.getIntegrationAmount());
        responseBody.setFreightAmount(shopOrderDetail.getFreightAmount());
        responseBody.setTaxAmount(shopOrderDetail.getTax());
        responseBody.setOrderSn(shopOrderDetail.getOrderSn());
        responseBody.setPayType(shopOrderDetail.getPayType());
        responseBody.setReceiverName(shopOrderDetail.getReceiverName());
        responseBody.setReceiverPhone(shopOrderDetail.getReceiverPhone());
        responseBody.setReceiverCity(shopOrderDetail.getReceiverCity());
        responseBody.setAddress(shopOrderDetail.getReceiverProvince() + " " + shopOrderDetail.getReceiverCity() + " " + shopOrderDetail.getReceiverRegion() + " " + shopOrderDetail.getReceiverDetailAddress());
        responseBody.setDeliveryCompany(shopOrderDetail.getDeliveryCompany());
        responseBody.setReceiverPostCode(shopOrderDetail.getReceiverPostCode());
        responseBody.setAreaCode(shopOrderDetail.getAreaCode());
        responseBody.setReceiverDetailAddress(shopOrderDetail.getReceiverDetailAddress());
        responseBody.setWarehouseType(shopOrderDetail.getWarehouseType());
        responseBody.setRemittanceOrderNo(shopOrderDetail.getRemittanceOrderNo());
        responseBody.setBillType(shopOrderDetail.getBillType());
        responseBody.setNote(shopOrderDetail.getNote());
        responseBody.setRefundStatus(getOrderListModel.getRefundStatus());
        responseBody.setChargeAmount(shopOrderDetail.getChargeAmount());
        if(shopOrderDetail.getTakeDeliveryRecordList() != null && shopOrderDetail.getTakeDeliveryRecordList().size() > 0){
            responseBody.setTakeDelivery(true);
        }
    }

    /**
     * 获取订单状态
     */
    public void handleGetOrderStatus(GetOrderStatusResponseBody responseBody, GetOrderStatusRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetOrderStatus(requestBody);
        //3. 处理返回数据
        this.setGetOrderStatusResponseBody(responseBody,requestBody);
    }

    public void checkGetOrderStatus(GetOrderStatusRequestBody requestBody) {

    }

    public void setGetOrderStatusResponseBody(GetOrderStatusResponseBody responseBody, GetOrderStatusRequestBody requestBody) {
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getOrderId());
        responseBody.setStatus(shopOrder.getStatus());
    }

    /**
     * 取消订单
     */
    public void handleCancelOrder(CancelOrderResponseBody responseBody, CancelOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkCancelOrder(requestBody);
        //3. 处理返回数据
        this.setCancelOrderResponseBody(responseBody,requestBody);
    }

    public void checkCancelOrder(CancelOrderRequestBody requestBody) {

    }

    public void setCancelOrderResponseBody(CancelOrderResponseBody responseBody, CancelOrderRequestBody requestBody) {
        try {
            CacheUtil.getLock(CacheKeyConstant.ALTER_ORDER_FORM + requestBody.getId());
            //锁单再操作订单数据
            ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
            //3.取消订单
            if(!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单已支付或者已取消");
            }
            //4.回滚库存
            cancelOrderHandler.handle(shopOrder);

            shopOrderService.cancelOrder(requestBody.getId());

            //5.返回积分
            shopIntegrationChangeHistoryService.shopConsume(shopOrder, IntegrationChangeType.ADD.getCode());
            //6.如果使用了优惠券，则退回优惠券
            //回退优惠券
            couponTools.refundCoupon(shopOrder);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {
            CacheUtil.unlock(CacheKeyConstant.ALTER_ORDER_FORM + requestBody.getId());
        }
    }

    /**
     * 确认订单
     */
    public void handleConfirmOrder(ConfirmOrderResponseBody responseBody, ConfirmOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkConfirmOrder(requestBody);
        //3. 处理返回数据
        this.setConfirmOrderResponseBody(responseBody,requestBody);
    }

    public void checkConfirmOrder(ConfirmOrderRequestBody requestBody) {

    }

    public void setConfirmOrderResponseBody(ConfirmOrderResponseBody responseBody, ConfirmOrderRequestBody requestBody) {
        //更新数据库
        shopOrderService.updateOrderStatus(requestBody.getId(), OrderStatusEnum.RECEIVED.getCode());
        //收货完成发送APP通知
//        String msg = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_MSG5);
//        new Thread(new SendAppNoticeThread( msg)).start();
    }

    /**
     * 获取各状态订单数量
     */
    public void handleGetOrderStatusNumByMember(GetOrderStatusNumByMemberResponseBody responseBody, GetOrderStatusNumByMemberRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetOrderStatusNumByMember(requestBody);
        //3. 处理返回数据
        this.setGetOrderStatusNumByMemberResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkGetOrderStatusNumByMember(GetOrderStatusNumByMemberRequestBody requestBody) {

    }

    public void setGetOrderStatusNumByMemberResponseBody(GetOrderStatusNumByMemberResponseBody responseBody, GetOrderStatusNumByMemberRequestBody requestBody, ShopMemberModel shopMemberModel) {
        responseBody.setGetOrderStatusNumByMemberModelList(shopOrderService.getOrderStatusNumByMember(shopMemberModel.getId()));
    }

    /**
     * 修改订单信息
     */
    public void handleUpdateOrder(UpdateOrderResponseBody responseBody, UpdateOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkUpdateOrder(requestBody);
        //3. 处理返回数据
        this.setUpdateOrderResponseBody(responseBody,requestBody);
    }

    public void checkUpdateOrder(UpdateOrderRequestBody requestBody) {

    }

    public void setUpdateOrderResponseBody(UpdateOrderResponseBody responseBody, UpdateOrderRequestBody requestBody) {
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
        updateOrderById(requestBody, shopOrder);
    }

    //修改订单信息
    public void updateOrderById(UpdateOrderRequestBody requestBody, ShopOrder shopOrder) {
        shopOrder.setReceiverName(requestBody.getName());
        shopOrder.setReceiverPhone(requestBody.getPhoneNumber());
        shopOrder.setReceiverPostCode(requestBody.getPostCode());
        shopOrder.setReceiverProvince(requestBody.getProvince());
        shopOrder.setReceiverRegion(requestBody.getRegion());
        shopOrder.setReceiverCity(requestBody.getCity());
        shopOrder.setReceiverDetailAddress(requestBody.getDetailAddress());
        shopOrder.setAreaCode(requestBody.getAreaCode());
        shopOrderService.updateById(shopOrder);
    }

    /**
     * 物流信息
     */
    public void handleOrderFollow(OrderFollowResponseBody responseBody, OrderFollowRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkOrderFollow(requestBody);
        //3. 处理返回数据
        this.setOrderFollowResponseBody(responseBody,requestBody);
    }

    public void checkOrderFollow(OrderFollowRequestBody requestBody) {

    }

    public void setOrderFollowResponseBody(OrderFollowResponseBody responseBody, OrderFollowRequestBody requestBody) {
        responseBody.setKuaidiResponseList(kuaidiHandler.doPost(shopOrderService.getById(requestBody.getId()), "desc"));
    }

    /**
     * 上传凭证
     */
    public void handleUploadCertificate(UploadCertificateResponseBody responseBody, UploadCertificateRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkUploadCertificate(requestBody);
        //3. 处理返回数据
        this.setUploadCertificateResponseBody(responseBody,requestBody);
    }

    public void checkUploadCertificate(UploadCertificateRequestBody requestBody) {

    }

    public void setUploadCertificateResponseBody(UploadCertificateResponseBody responseBody, UploadCertificateRequestBody requestBody) {
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
        if (!PayTypeEnum.BANK.getCode().equals(shopOrder.getPayType()) && !PayTypeEnum.CHEQUE.getCode().equals(shopOrder.getPayType())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该支付方式不支持上传汇款凭证");
        }
        this.updateOrderByRemittance(requestBody, shopOrder);
        sendEmailTools.sendEmailByBankRemittance(shopOrder);
    }

    public boolean updateOrderByRemittance(UploadCertificateRequestBody requestBody, ShopOrder shopOrder) {
        shopOrder.setRemittanceAmount(requestBody.getRemittanceAmount());
        shopOrder.setRemittanceBankAccount(requestBody.getRemittanceBankAccount());
        shopOrder.setRemittanceCertificate(requestBody.getRemittanceCertificate());
        shopOrder.setRemittanceOrderNo(requestBody.getRemittanceOrderNo());
        return shopOrderService.updateById(shopOrder);
    }

    /**
     * 上传凭证
     */
    public void handleGetCertificate(GetCertificateResponseBody responseBody, GetCertificateRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetCertificate(requestBody);
        //3. 处理返回数据
        this.setGetCertificateResponseBody(responseBody,requestBody);
    }

    public void checkGetCertificate(GetCertificateRequestBody requestBody) {

    }

    public void setGetCertificateResponseBody(GetCertificateResponseBody responseBody, GetCertificateRequestBody requestBody) {
        ShopOrder shopOrder = shopOrderService.getById(requestBody.getId());
        responseBody.setId(shopOrder.getId());
        responseBody.setRemittanceOrderNo(shopOrder.getRemittanceOrderNo());
        responseBody.setRemittanceCertificate(shopOrder.getRemittanceCertificate());
        responseBody.setRemittanceAmount(shopOrder.getRemittanceAmount());
        responseBody.setRemittanceBankAccount(shopOrder.getRemittanceBankAccount());
        responseBody.setStatus(shopOrder.getStatus());
        responseBody.setPayType(shopOrder.getPayType());
    }




    public void handleGetWayBillInfo(GetWayBillResponseBody responseBody, OrderFollowRequestBody requestBody, HttpServletRequest request) {

        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetOrderId(requestBody);
        //3. 处理返回数据
        this.setGetWayBillInfo(responseBody,requestBody);
    }

    private void checkGetOrderId(OrderFollowRequestBody requestBody) {
    }
    private void setGetWayBillInfo(GetWayBillResponseBody responseBody, OrderFollowRequestBody requestBody) {
        responseBody.setWayBillInfo(shopOrderDeliveryService.getWayBillInfoByOrderId(requestBody.getId()));
    }

    public void handleUpdateOrderChargeAmount(UpdateOrderResponseBody responseBody, UpdateOrderRequestBody requestBody, HttpServletRequest request) {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //3. 处理返回数据
        this.setUpdateOrderChargeAmount(responseBody,requestBody);
    }

    private synchronized void setUpdateOrderChargeAmount(UpdateOrderResponseBody responseBody, UpdateOrderRequestBody requestBody) {
        Long orderId = requestBody.getId();
        //payType为数据库Id
        Integer payType = requestBody.getPayType();
        if(orderId == null || payType == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"参数错误");
        }
        ShopOrder shopOrder = shopOrderService.getById(orderId);
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(shopOrder.getStatus())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单不是待付款状态");
        }

        ShopPayTypeStatus payTypeStatus = shopPayTypeStatusService.lambdaQuery()
                .eq(ShopPayTypeStatus::getId, requestBody.getPayType())
                .eq(ShopPayTypeStatus::getEnabled, 1)
                .one();
        if (payTypeStatus != null) {
            BigDecimal payAmount = shopOrder.getTotalAmount().add(shopOrder.getTax()).add(shopOrder.getFreightAmount())
                    .subtract(shopOrder.getCouponAmount())
                    .subtract(shopOrder.getMemberDiscountAmount())
                    .subtract(shopOrder.getIntegrationAmount())
                    .subtract(shopOrder.getShippingCouponAmount());
            BigDecimal chargeAmount = BigDecimal.ZERO;
            if (payTypeStatus.getEnabledCharge()) {
                chargeAmount = payAmount.multiply(payTypeStatus.getChargePercent()).setScale(2, RoundingMode.HALF_UP);
                if (requestBody.getChargeAmount().compareTo(chargeAmount)!=0) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手续费不正确");
                }
            }else {
                if (requestBody.getChargeAmount().compareTo(BigDecimal.ZERO)!=0) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手续费不正确");
                }
            }
            Integer enumCode = PayTypeEnum.getEnumByType(payTypeStatus.getType().trim()).getCode();
            shopOrderService.lambdaUpdate()
                    .set(ShopOrder::getChargeAmount, chargeAmount)
                    .set(ShopOrder::getPayType, enumCode)
                    .set(ShopOrder::getPayAmount, payAmount.add(chargeAmount))
                    .eq(ShopOrder::getId, requestBody.getId())
                    .update();
        }else{
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"支付渠道不存在");
        }
    }
}
