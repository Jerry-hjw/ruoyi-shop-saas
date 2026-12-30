package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.smc.model.SmcGetOrderDetailProductModel;
import com.ruoyi.smc.model.SmcOrderDetailModel;
import com.ruoyi.smc.model.SmcOrderDetailProductModel;
import com.ruoyi.smc.model.response.GetOrderDetailResponseBody;
import com.ruoyi.smc.service.ISmcOrderService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class SmcOrderApiTools extends SmcBaseTools{

    @Autowired
    private ISmcOrderService orderService;

    public Integer getCurrentMonthlyOrderQty(Long distributorId){
        Date beginTime = DateUtils.getMonthStartDate();
        Date endTime = DateUtils.getMonthEndDate();
        return orderService.getQtyByDistributor(distributorId, beginTime, endTime);
    }

    //本月已完成的订单的佣金
    public BigDecimal getMonthlyCommission(Long distributorId){
        Date beginTime = DateUtils.getMonthStartDate();
        Date endTime = DateUtils.getMonthEndDate();
        return orderService.getCompleteCommission(distributorId, beginTime, endTime);
    }

    //所有进行中订单佣金
    public BigDecimal getProgressCommission(Long distributorId){
        Integer[] status = {OrderStatusEnum.PAYMENTED.getCode(), OrderStatusEnum.SHIPPED.getCode(), OrderStatusEnum.RECEIVED.getCode()};
        return orderService.getCommissionByStatus(distributorId, status, null, null, null);

    }

    //获取订单列表
    public TableDataInfo getOrderList(Integer[] status, String startTime, String endTime, String searchValue, Long distributorId,  Integer currentPage, Integer pageSize){
        if(StringUtils.isNotEmpty(startTime)){
            startTime = startTime + " 00:00:00";
        }
        if(StringUtils.isNotEmpty(endTime)){
            endTime = endTime + " 23:59:59";
        }

        TableDataInfo source = orderService.getList(distributorId, status, startTime, endTime, searchValue, currentPage, pageSize);


//        TableDataInfo dataInfo = new TableDataInfo();
//        List<SmcOrderListModel> dataList = new ArrayList<>();
//        if(source != null){
//            List<SmcGetOrderListModel> list = (List<SmcGetOrderListModel>)source.getRows();
//            for (SmcGetOrderListModel model : list){
//                SmcOrderListModel item = new SmcOrderListModel();
//                item.setId(model.getId());
//                item.setOrderSn(model.getOrderSn());
//                item.setCreateTime(DateFormatUtils.format(model.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
//                item.setStatus(model.getStatus());
//                item.setMemberId(model.getMemberId());
//                item.setMemberName(model.getMemberName());
//                item.setPhone(model.getPhone());
//                item.setPayAmount(model.getPayAmount().setScale(2, BigDecimal.ROUND_HALF_UP));
//
//                if(distributorId.equals(model.getDistributorId())){
//                    item.setCommissionLevel(1);
//                    if(model.getDistributorProfit() != null){
//                        item.setDistributorProfit(model.getDistributorProfit().setScale(2, BigDecimal.ROUND_HALF_UP));
//                    } else {
//                        item.setDistributorProfit(BigDecimal.ZERO);
//                    }
//                } else {
//                    item.setCommissionLevel(2);
//                    if(model.getSecondDistributorProfit() != null){
//                        item.setDistributorProfit(model.getSecondDistributorProfit().setScale(2, BigDecimal.ROUND_HALF_UP));
//                    } else {
//                        item.setDistributorProfit(BigDecimal.ZERO);
//                    }
//                }
//                dataList.add(item);
//            }
//        } else {
//            return dataInfo;
//        }
//
//        dataInfo.setTotal(source.getTotal());
//        dataInfo.setRows(dataList);
        return source;
    }

    //获取销售员订单列表
    public TableDataInfo getOrderListByPromoter(String promoterId,  Integer[] status, String startTime, String endTime, String searchValue, Integer currentPage, Integer pageSize){
        if(StringUtils.isNotEmpty(startTime)){
            startTime = startTime + " 00:00:00";
        }
        if(StringUtils.isNotEmpty(endTime)){
            endTime = endTime + " 23:59:59";
        }

        return orderService.getListByPromoter(promoterId, status, startTime, endTime, searchValue, currentPage, pageSize);
    }


    //获取订单列表的总佣金 根据status、time
    public BigDecimal getCommissionByStatus(Integer[] status, String startTime, String endTime, String searchValue, Long distributorId) throws Exception{
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }

        return orderService.getCommissionByStatus(distributorId, status, start, end, searchValue);
    }

    public BigDecimal getPromoterCommissionByStatus(Integer[] status, String startTime, String endTime, String searchValue, String promoterId) throws Exception{
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }
        return orderService.getPromoterCommissionByStatus(promoterId, status, start, end, searchValue);
    }

    public BigDecimal getMemberCommissionByStatus(Integer[] status, String startTime, String endTime, String searchValue,Long distributorId, Long memberId, String promoterId) throws Exception{
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }

        return orderService.getMemberCommissionByStatus(distributorId, memberId, promoterId, status, start, end, searchValue);
    }

    public void getOrderDetail(String orderSn,  GetOrderDetailResponseBody responseBody, Long distributorId, Long memberId){
        SmcOrderDetailModel detailModel = orderService.getOrderDetail(orderSn);
        if(!(distributorId.equals(detailModel.getDistributorId()) || distributorId.equals(detailModel.getSecDistributorId())
                || memberId.equals(detailModel.getMemberId()))){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该订单不属于你，无法查看");
        }

        responseBody.setId(detailModel.getId());
        responseBody.setOrderSn(detailModel.getOrderSn());
        responseBody.setStatus(detailModel.getStatus());
        responseBody.setPaymentTime(DateFormatUtils.format(detailModel.getPaymentTime(), "yyyy-MM-dd HH:mm:ss"));
        responseBody.setPayType(detailModel.getPayType());
        responseBody.setWarehouseType(detailModel.getWarehouseType());
        responseBody.setMemberName(detailModel.getMemberName());
        responseBody.setPhone(detailModel.getPhone());
        responseBody.setPayAmount(detailModel.getPayAmount());
        responseBody.setTotalAmount(detailModel.getTotalAmount());
        responseBody.setFreightAmount(detailModel.getFreightAmount());
        responseBody.setTaxAmount(detailModel.getTax());
        responseBody.setShippingCouponAmount(detailModel.getShippingCouponAmount());
        responseBody.setCouponAmount(detailModel.getCouponAmount());
        responseBody.setIntegrationAmount(detailModel.getIntegrationAmount());
        responseBody.setMemberDiscountAmount(detailModel.getMemberDiscountAmount());
        responseBody.setNote(detailModel.getNote());
        if(distributorId.equals(detailModel.getSecDistributorId())){
            responseBody.setCommissionLevel(2);
        } else {
            responseBody.setCommissionLevel(1);
        }
        if(distributorId.equals(detailModel.getDistributorId())){
            if(detailModel.getDistributorProfit() != null){
                responseBody.setDistributorProfit(detailModel.getDistributorProfit().setScale(2, BigDecimal.ROUND_HALF_UP));
            } else {
                responseBody.setDistributorProfit(BigDecimal.ZERO);
            }
        } else {
            if(detailModel.getSecondDistributorProfit() != null){
                responseBody.setDistributorProfit(detailModel.getSecondDistributorProfit().setScale(2, BigDecimal.ROUND_HALF_UP));
            } else {
                responseBody.setDistributorProfit(BigDecimal.ZERO);
            }
        }
        if(detailModel.getOrderItemList() != null){
            for(SmcGetOrderDetailProductModel model : detailModel.getOrderItemList()){
                SmcOrderDetailProductModel item = new SmcOrderDetailProductModel();
                item.setProductId(model.getProductId());
                item.setName(model.getProductName());
                item.setPic(model.getProductPic());
                item.setPrice(model.getProductPrice());
                item.setProductQuantity(model.getProductQuantity());
//                item.setPromotionType(model.getPromotionType());
                if(distributorId.equals(detailModel.getDistributorId())){
                    item.setCommissionPrice(model.getDistributorProfit());
                } else {
                    item.setCommissionPrice(model.getSecondDistributorProfit());
                }
                responseBody.getOrderDetailProducts().add(item);
            }
        }
    }

    //获取订单列表
    public TableDataInfo getMemberOrderList(Integer[] status, String startTime, String endTime,Long distributorId, Long memberId, String promoterId, String searchValue,  Integer currentPage, Integer pageSize) {
        if(StringUtils.isNotEmpty(startTime)){
            startTime = startTime + " 00:00:00";
        }
        if(StringUtils.isNotEmpty(endTime)){
            endTime = endTime + " 23:59:59";
        }
        return orderService.getMemberOrderList(distributorId, memberId, promoterId, status, startTime, endTime, searchValue, currentPage, pageSize);
    }
}
