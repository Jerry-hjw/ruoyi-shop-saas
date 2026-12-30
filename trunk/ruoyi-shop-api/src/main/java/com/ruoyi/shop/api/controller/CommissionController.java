package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.model.AllianceProfitDetailModel;
import com.ruoyi.model.DistributorProfitDetailModel;
import com.ruoyi.model.DistributorProfitHistoryModel;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.RefundTypeEnum;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.CommissionModel;
import com.ruoyi.shop.model.api.request.body.GetCommissionDetailRequestBody;
import com.ruoyi.shop.model.api.request.body.GetCommissionListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetCommissionOrderListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetCommissionProfileRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.model.api.response.body.product.GetCommissionProfileResponseBody;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/commission")
public class CommissionController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final TokenService tokenService;
    private final IShopMemberService shopMemberService;
    private final IShopDistributorService iShopDistributorService;
    private final IErpAccountChangeHistoryService iErpAccountChangeHistoryService;
    private final IShopOrderService shopOrderService;

    @RequestMapping(value = "/getCommissionProfile", method = RequestMethod.POST)
    public ApiResponse<GetCommissionProfileResponseBody> getCommissionProfile(@RequestBody ApiRequest<GetCommissionProfileRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommissionProfileResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommissionController getCommissionProfile Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCommissionProfileResponseBody responseBody = new GetCommissionProfileResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //查询分销商数据
            CommissionModel commissionModel = iShopDistributorService.getCommissionModelByMemberId(member.getId());
//            CommissionModel commissionModel = iShopDistributorService.getCommissionModel(member.getDistributorId());
            GetCommissionProfileResponseBody getCommissionProfileResponseBody = new GetCommissionProfileResponseBody();
            getCommissionProfileResponseBody.setAvailableBalance(commissionModel.getAvailableBalance());
            getCommissionProfileResponseBody.setDistributorCode(commissionModel.getDistributorCode());
            getCommissionProfileResponseBody.setFrozenBalance(commissionModel.getFrozenBalance());
            getCommissionProfileResponseBody.setId(commissionModel.getId());
            getCommissionProfileResponseBody.setMemberId(commissionModel.getMemberId());
            getCommissionProfileResponseBody.setFranchiseeId(commissionModel.getFranchiseeId());
            Date beginTime = DateUtils.getMonthStartDate();
            Date endTime = DateUtils.getMonthEndDate();
            if (member.getDistributorId() != null) {
                ShopDistributor distributor = iShopDistributorService.getById(member.getDistributorId());
                getCommissionProfileResponseBody.setDistributorCode(distributor.getDistributorCode());
                getCommissionProfileResponseBody.setOrderNum(shopOrderService.getCountByDistributorId(member.getDistributorId(),beginTime,endTime));
                getCommissionProfileResponseBody.setMemberMonthNum(iShopDistributorService.getMemberCountByDistributorId(member.getDistributorId(),beginTime,endTime));
                getCommissionProfileResponseBody.setMemberTotalNum(iShopDistributorService.getMemberCountByDistributorId(member.getDistributorId(),null,null));
            }
            apiResponse.setBody(getCommissionProfileResponseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommissionProfileResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommissionProfileResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommissionController getCommissionProfile End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getCommissionList", method = RequestMethod.POST)
    public ApiResponse<GetCommissionListResponseBody> getCommissionList(@RequestBody ApiRequest<GetCommissionListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommissionListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommissionController getCommissionList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCommissionListResponseBody responseBody = new GetCommissionListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());

            // 查询
            TableDataInfo rspData = iErpAccountChangeHistoryService.getMemberProfitHistoryModelList(member.getId()
                    , apiRequest.getBody().getStatus()
                    , apiRequest.getBody().getStart()
                    , apiRequest.getBody().getEnd()
                    , apiRequest.getBody().getCurrentPage()
                    , apiRequest.getBody().getPageSize()
            );
            List<GetCommissionListModel> resultModelList = new ArrayList<>();
            GetCommissionListModel resultModel;
            List<DistributorProfitHistoryModel> modelList = (List<DistributorProfitHistoryModel>) rspData.getRows();
            for (DistributorProfitHistoryModel model : modelList) {
                resultModel = new GetCommissionListModel();
                resultModel.setCreateTime(model.getCreateTime());
                resultModel.setId(model.getHistoryId());
                resultModel.setDepositedAmount(model.getDepositedAmount());
                resultModel.setWithdrawAmount(model.getWithdrawAmount());
                resultModel.setType(model.getDistributorProfitStatus());
                resultModel.setProject(model.getProject());
                resultModel.setApproveTime(model.getApproveTime());
                resultModel.setOriginalNo(model.getOriginalNo());
                resultModel.setRemark(model.getRemark());
                resultModelList.add(resultModel);
            }

            responseBody.setGetCommissionListModels(resultModelList);
            responseBody.setTotal(rspData.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommissionListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommissionListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommissionController getCommissionList End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getCommissionDetail", method = RequestMethod.POST)
    public ApiResponse<GetCommissionDetailResponseBody> getCommissionDetail(@RequestBody ApiRequest<GetCommissionDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommissionDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommissionController getCommissionDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCommissionDetailResponseBody responseBody = new GetCommissionDetailResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            Boolean isWithdraw = apiRequest.getBody().getIsWithdraw();
            String type = apiRequest.getBody().getType();
            Long id = apiRequest.getBody().getId();

            if (isWithdraw) {
                DistributorProfitDetailModel detailModel = iErpAccountChangeHistoryService.getCommissionDetail(id, isWithdraw);
                responseBody.setWithdrawStatus(detailModel.getWithdrawStatus());
                responseBody.setWithdrawAmount(detailModel.getWithdrawAmount());
                responseBody.setWithdrawTime(detailModel.getWithdrawTime());
                responseBody.setWithdrawCharge(detailModel.getWithdrawCharge() == null ? BigDecimal.ZERO : detailModel.getWithdrawCharge());
                responseBody.setBankCardNumber(detailModel.getBankCardNumber());
                responseBody.setWithdrawSerialNumber(detailModel.getWithdrawSerialNumber());
                responseBody.setArrivalAmount(detailModel.getArrivalAmount() == null ? BigDecimal.ZERO : detailModel.getArrivalAmount());
            } else {
                if ("distribute".equals(type)) {
                    DistributorProfitDetailModel detailModel = iErpAccountChangeHistoryService.getCommissionDetail(id, isWithdraw);
                    responseBody.setStatus(detailModel.getStatus());
                    responseBody.setOrderSn(detailModel.getOrderSn());
                    responseBody.setOrderTime(detailModel.getOrderTime());
                    responseBody.setCommissionTime(detailModel.getCommissionTime());
                    responseBody.setPayAmount(detailModel.getPayAmount());
                    responseBody.setCommissionAmount(detailModel.getCommissionAmount());
                    responseBody.setReceiverName(detailModel.getReceiverName());
                    responseBody.setReceiverPhone(detailModel.getReceiverPhone());
                    responseBody.setWarehouseType(detailModel.getWarehouseType());

                    if (detailModel.getRefundType() != null && detailModel.getRefundType() == RefundTypeEnum.RETURN_PARTIAL.getCode().intValue()) {
//                BigDecimal refundTax = detailModel.getTax() == null || detailModel.getTax().signum() == 0 ? BigDecimal.ZERO : detailModel.getTax().multiply(detailModel.getRefundPercent());
//                BigDecimal refundIntegrationAmount = detailModel.getIntegrationAmount() == null || detailModel.getIntegrationAmount().signum() == 0 ? BigDecimal.ZERO : detailModel.getIntegrationAmount().multiply(detailModel.getRefundPercent());
//                BigDecimal refundShippingAmount = detailModel.getIsReturnFreight() == null || detailModel.getIsReturnFreight() == IsReturnFreightEnum.FALSE.getCode().intValue() ? BigDecimal.ZERO : detailModel.getFreightAmount();
//                BigDecimal refundTradeAmount = detailModel.getRefundSaleAmount().subtract(refundIntegrationAmount).add(refundShippingAmount).add(refundTax);
//                responseBody.setRefundAmount(refundTradeAmount.setScale(2, BigDecimal.ROUND_HALF_UP));
                        responseBody.setRefundPercent(detailModel.getRefundPercent().multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_DOWN));
                        responseBody.setTotalAmount(detailModel.getTotalAmount());
                        responseBody.setRefundAmount(detailModel.getRefundSaleAmount());
                    }
                } else if ("alliance".equals(type)) {
                    AllianceProfitDetailModel detailModel = this.iErpAccountChangeHistoryService.getCommissionAllianceDetail(id);
                    responseBody.setSettleSn(detailModel.getSettleSn());
                    responseBody.setSettleAmount(detailModel.getSettleAmountTotal());
                    responseBody.setSettleAmountTotal(detailModel.getAmountTotal());
                    responseBody.setSettleTime(detailModel.getCreateTime());
                    responseBody.setBaseProfitPercent(detailModel.getBaseProfitPercent().stripTrailingZeros().toPlainString());
                    responseBody.setSuperProfitPercent(detailModel.getSuperProfitPercent().stripTrailingZeros().toPlainString());
                    responseBody.setBaseAmount(detailModel.getSaleAmountFrom());
                    responseBody.setSuperAmount(detailModel.getAmountTotal().subtract(detailModel.getSaleAmountFrom()));
                }

            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommissionDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommissionDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommissionController getCommissionDetail End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getCommissionOrderList", method = RequestMethod.POST)
    public ApiResponse<GetCommissionOrderListResponseBody> getCommissionOrderList(@RequestBody ApiRequest<GetCommissionOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommissionOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CommissionController getCommissionOrderList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCommissionOrderListResponseBody responseBody = new GetCommissionOrderListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);

            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            //查询分销商数据
            ShopOrder form = new ShopOrder();
            form.setDistributorId(member.getDistributorId());
            form.setBeginTime(apiRequest.getBody().getBeginTime());
            form.setEndTime(apiRequest.getBody().getEndTime());
            List<ShopOrder> shopOrderList = iShopDistributorService.getDistributorOrderList(form);
            List<CommissionOrderDetailModel> commissionOrderDetailModelList = new ArrayList<>();
            CommissionOrderDetailModel model;
            for(ShopOrder shopOrder : shopOrderList){
                model = new CommissionOrderDetailModel();
                model.setOrderSn(shopOrder.getOrderSn());
                model.setStatus(shopOrder.getStatus());
                model.setSettlementStatus(shopOrder.getSettlementStatus());
                model.setReturnStatus(shopOrder.getReturnStatus());
                model.setCreateTime(DateFormatUtils.format(shopOrder.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));

                if (shopOrder.getDistributorRank() == 1) {
                    // 预计佣金
                    model.setDistributorProfit(shopOrder.getDistributorProfit());
                    // 实际佣金
                    model.setActualRefund(shopOrder.getActualRefund());
                } else {
                    model.setDistributorProfit(shopOrder.getSecondDistributorProfit());
                    model.setActualRefund(shopOrder.getSecondDistributorCommission());
                }

                commissionOrderDetailModelList.add(model);
            }
            responseBody.setCommissionOrderDetailModelList(commissionOrderDetailModelList);

            apiResponse.setBody(responseBody);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommissionOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommissionOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------CommissionController getCommissionOrderList End---------------");
        }
        return apiResponse;
    }

}
