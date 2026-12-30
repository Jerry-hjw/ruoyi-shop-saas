package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignApproveDistributorRequestBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditDistributorRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.mapper.ShopDistributorMapper;
import com.ruoyi.shop.model.AmountOfMoney;
import com.ruoyi.shop.model.CommissionModel;
import com.ruoyi.shop.service.*;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 分销商Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@Service
public class ShopDistributorServiceImpl extends ServiceImpl<ShopDistributorMapper, ShopDistributor> implements IShopDistributorService {

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopBankAccountService iShopBankAccountService;
    @Autowired
    private IShopOrderService orderService;
    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;
    @Autowired
    private AsyncHandler asyncHandler;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private ForeignPostTools foreignPostTools;

    @Override
    public ShopDistributor getValidById(Long id) {
        LambdaQueryWrapper<ShopDistributor> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopDistributor::getId, id);
        lqw.eq(ShopDistributor::getAuditStatus, DistributorStatus.APPROVED.getCode());
        lqw.eq(ShopDistributor::getStatus, "1");
        return this.getOne(lqw);
    }

    //同步数据接口
    @Override
    public void updateDistributorPlatforms(ShopDistributor shopDistributor, ShopMember shopMember,String suffixUrl) {
        ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        ForeignEditDistributorRequestBody body = new ForeignEditDistributorRequestBody();
        BeanUtils.copyProperties(shopDistributor, body);
        body.setMemberPhone(shopMember.getPhone());
        body.setMemberAreaCode(shopMember.getAreaCode());
        String url = platformCenter.getApiUrl()+suffixUrl;
        String resp = foreignPostTools.postToCenter(url, currentPlatform.getId(), platformCenter.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
        }
    }

    //同步数据接口
    @Override
    public void approveDistributorPlatforms(ShopDistributor shopDistributor, ShopMember shopMember,String suffixUrl) {
        ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        ForeignApproveDistributorRequestBody body = new ForeignApproveDistributorRequestBody();
        BeanUtils.copyProperties(shopDistributor, body);
        body.setMemberPhone(shopMember.getPhone());
        body.setMemberAreaCode(shopMember.getAreaCode());
        String url = platformCenter.getApiUrl()+suffixUrl;
        String resp = foreignPostTools.postToCenter(url, currentPlatform.getId(), platformCenter.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
        }

    }

    @Override
    public ShopDistributor getByMemberAndNotRejected(Long shopMemberId){
        return baseMapper.getByMemberAndNotRejected(shopMemberId);
    }

    @Override
    public Integer getMemberCountByDistributorId(Long id, Date beginTime, Date endTime) {
        return baseMapper.getMemberCountByDistributorId(id, beginTime, endTime);
    }


    @Override
    public List<ShopDistributor> getShopDistributors(ShopDistributor shopDistributor) {
        return baseMapper.selectShopDistributors(shopDistributor);
    }

    @Override
    public List<ShopDistributor> getValidShopDistributors() {
        return this.list(new LambdaQueryWrapper<ShopDistributor>().
                eq(ShopDistributor::getStatus, 1)
                .eq(ShopDistributor::getAuditStatus, 1));
    }

    @Override
    public ShopDistributor getShopDistributorById(Long id) {
        LambdaQueryWrapper<ShopDistributor> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopDistributor::getId, id)
                .eq(ShopDistributor::getStatus, 1)
                .eq(ShopDistributor::getAuditStatus, 1);
        return baseMapper.selectOne(lqw);
    }

    @Override
    public AmountOfMoney getAmountOfMoney() {
        return baseMapper.selectAmountOfMoney();
    }

    @Override
    public CommissionModel getCommissionModel(Long id) {
        return baseMapper.selectCommissionModel(id);
    }

    @Override
    public ShopDistributor getByInvitationCode(String invitationCode) {
        LambdaQueryWrapper<ShopDistributor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopDistributor::getDistributorCode, invitationCode)
                .eq(ShopDistributor::getAuditStatus, 1)
                .eq(ShopDistributor::getStatus, 1);
        List<ShopDistributor> shopDistributorList = this.list(queryWrapper);
        if (shopDistributorList.size() > 0) {
            return shopDistributorList.get(0);
        }
        return null;
    }

    @Override
    public ShopDistributor getByEffectiveInvitationCode(String invitationCode) {
        LambdaQueryWrapper<ShopDistributor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopDistributor::getDistributorCode, invitationCode);
        queryWrapper.eq(ShopDistributor::getAuditStatus, 1);
        queryWrapper.eq(ShopDistributor::getStatus, 1);
        List<ShopDistributor> shopDistributorList = this.list(queryWrapper);
        if (shopDistributorList.size() > 0) {
            return shopDistributorList.get(0);
        }
        return null;
    }

    @Override
    public ShopDistributor getByMemberId(Long memberId) {
        ShopMember member = this.shopMemberService.getById(memberId);
        if (member == null || member.getDistributorId() == null) {
            return null;
        } else {
            return this.getById(member.getDistributorId());
        }
    }

    @Override
    public ShopDistributor getByEffectiveMemberId(Long memberId) {
        ShopMember member = this.shopMemberService.getById(memberId);
        if (member == null || member.getDistributorId() == null) {
            return null;
        } else {
            ShopDistributor shopDistributor = this.getById(member.getDistributorId());
            if (shopDistributor.getStatus().equals("1") && shopDistributor.getAuditStatus().equals(1)) {
                return this.getById(member.getDistributorId());
            } else {
                return null;
            }
        }
    }

    @Override
    public ShopDistributor getByMemberIdCode(Long memberId) {
        ShopMember member = this.shopMemberService.getById(memberId);
        if (member == null || StringUtils.isEmpty(member.getReferralCode())) {
            return null;
        } else {
            return this.getByInvitationCode(member.getReferralCode());
        }
    }

    @Override
    public ShopDistributor getByMemberIdCodeEffective(Long memberId) {
        ShopMember member = this.shopMemberService.getById(memberId);
        if (member == null || StringUtils.isEmpty(member.getReferralCode())) {
            return null;
        } else {
            return this.getByEffectiveInvitationCode(member.getReferralCode());
        }
    }

    @Override
    public List<ShopOrder> getDistributorOrderList(ShopOrder shopOrder) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        if (shopOrder.getSettleTimeBegin() != null) {
            lqw.ge(ShopOrder::getSettleTime, DateUtils.truncate(shopOrder.getSettleTimeBegin(), Calendar.DATE));
        }
        if (shopOrder.getSettleTimeEnd() != null) {
            lqw.lt(ShopOrder::getSettleTime, DateUtils.ceiling(shopOrder.getSettleTimeEnd(), Calendar.DATE));
        }
        if (shopOrder.getCompleteTimeBegin() != null) {
            lqw.ge(ShopOrder::getCompleteTime, DateUtils.truncate(shopOrder.getCompleteTimeBegin(), Calendar.DATE));
        }
        if (shopOrder.getCompleteTimeEnd() != null) {
            lqw.lt(ShopOrder::getCompleteTime, DateUtils.ceiling(shopOrder.getCompleteTimeEnd(), Calendar.DATE));
        }
        if (StringUtils.isNotBlank(shopOrder.getMemberUsername())) {
            lqw.like(ShopOrder::getMemberUsername, shopOrder.getMemberUsername());
        }
        if (shopOrder.getTotalAmount() != null) {
            lqw.like(ShopOrder::getTotalAmount, shopOrder.getTotalAmount());
        }
        if (shopOrder.getPayAmount() != null) {
            lqw.like(ShopOrder::getPayAmount, shopOrder.getPayAmount());
        }
        if (shopOrder.getFreightAmount() != null) {
            lqw.like(ShopOrder::getFreightAmount, shopOrder.getFreightAmount());
        }
        if (shopOrder.getPromotionAmount() != null) {
            lqw.like(ShopOrder::getPromotionAmount, shopOrder.getPromotionAmount());
        }
        if (shopOrder.getIntegrationAmount() != null) {
            lqw.like(ShopOrder::getIntegrationAmount, shopOrder.getIntegrationAmount());
        }
        if (shopOrder.getCouponAmount() != null) {
            lqw.like(ShopOrder::getCouponAmount, shopOrder.getCouponAmount());
        }
        if (shopOrder.getDiscountAmount() != null) {
            lqw.like(ShopOrder::getDiscountAmount, shopOrder.getDiscountAmount());
        }
        if (shopOrder.getPayType() != null) {
            lqw.like(ShopOrder::getPayType, shopOrder.getPayType());
        }
        if (shopOrder.getSourceType() != null) {
            lqw.eq(ShopOrder::getSourceType, shopOrder.getSourceType());
        }
        if (shopOrder.getStatus() != null) {
            lqw.eq(ShopOrder::getStatus, shopOrder.getStatus());
        } else {
            lqw.in(ShopOrder::getStatus, Arrays.asList(
                    OrderStatusEnum.PAYMENTED.getCode(),
                    OrderStatusEnum.SHIPPED.getCode(),
                    OrderStatusEnum.RECEIVED.getCode(),
                    OrderStatusEnum.SUCCESS.getCode()));
        }
        if (shopOrder.getOrderType() != null) {
            lqw.eq(ShopOrder::getOrderType, shopOrder.getOrderType());
        }
        if (StringUtils.isNotBlank(shopOrder.getDeliveryCompany())) {
            lqw.like(ShopOrder::getDeliveryCompany, shopOrder.getDeliveryCompany());
        }
        if (StringUtils.isNotBlank(shopOrder.getDeliverySn())) {
            lqw.like(ShopOrder::getDeliverySn, shopOrder.getDeliverySn());
        }
        if (shopOrder.getAutoConfirmDay() != null) {
            lqw.like(ShopOrder::getAutoConfirmDay, shopOrder.getAutoConfirmDay());
        }
        if (shopOrder.getIntegration() != null) {
            lqw.like(ShopOrder::getIntegration, shopOrder.getIntegration());
        }
        if (shopOrder.getGrowth() != null) {
            lqw.like(ShopOrder::getGrowth, shopOrder.getGrowth());
        }
        if (StringUtils.isNotBlank(shopOrder.getPromotionInfo())) {
            lqw.like(ShopOrder::getPromotionInfo, shopOrder.getPromotionInfo());
        }
        if (shopOrder.getBillType() != null) {
            lqw.like(ShopOrder::getBillType, shopOrder.getBillType());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillHeader())) {
            lqw.like(ShopOrder::getBillHeader, shopOrder.getBillHeader());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillContent())) {
            lqw.like(ShopOrder::getBillContent, shopOrder.getBillContent());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillReceiverPhone())) {
            lqw.like(ShopOrder::getBillReceiverPhone, shopOrder.getBillReceiverPhone());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillReceiverEmail())) {
            lqw.like(ShopOrder::getBillReceiverEmail, shopOrder.getBillReceiverEmail());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverName())) {
            lqw.like(ShopOrder::getReceiverName, shopOrder.getReceiverName());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverPhone())) {
            lqw.like(ShopOrder::getReceiverPhone, shopOrder.getReceiverPhone());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverPostCode())) {
            lqw.like(ShopOrder::getReceiverPostCode, shopOrder.getReceiverPostCode());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverProvince())) {
            lqw.like(ShopOrder::getReceiverProvince, shopOrder.getReceiverProvince());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverCity())) {
            lqw.like(ShopOrder::getReceiverCity, shopOrder.getReceiverCity());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverRegion())) {
            lqw.like(ShopOrder::getReceiverRegion, shopOrder.getReceiverRegion());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverDetailAddress())) {
            lqw.like(ShopOrder::getReceiverDetailAddress, shopOrder.getReceiverDetailAddress());
        }
        if (StringUtils.isNotBlank(shopOrder.getNote())) {
            lqw.like(ShopOrder::getNote, shopOrder.getNote());
        }
        if (shopOrder.getConfirmStatus() != null) {
            lqw.like(ShopOrder::getConfirmStatus, shopOrder.getConfirmStatus());
        }
        if (shopOrder.getGainIntegration() != null) {
            lqw.like(ShopOrder::getGainIntegration, shopOrder.getGainIntegration());
        }
        if (shopOrder.getOrderSn() != null) {
            lqw.like(ShopOrder::getOrderSn, shopOrder.getOrderSn());
        }
        if (shopOrder.getCreateTime() != null) {
            lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(shopOrder.getCreateTime(), Calendar.DATE));
            lqw.ge(ShopOrder::getCreateTime, DateUtils.truncate(shopOrder.getCreateTime(), Calendar.DATE));
        }
        if (shopOrder.getWarehouseType() != null) {
            lqw.eq(ShopOrder::getWarehouseType, shopOrder.getWarehouseType());
        }

        if (shopOrder.getDistributorId() != null) {
            lqw.and(QueryWrapper -> QueryWrapper
                    .eq(ShopOrder::getDistributorId, shopOrder.getDistributorId())
                    .or()
                    .eq(ShopOrder::getSecDistributorId, shopOrder.getDistributorId()));
        }

        if (shopOrder.getSettlementStatus() != null) {
            lqw.eq(ShopOrder::getSettlementStatus, shopOrder.getSettlementStatus());
        } else {
            lqw.in(ShopOrder::getSettlementStatus, Arrays.asList(0, 1));
        }
        if (shopOrder.getMemberId() != null) {
            lqw.eq(ShopOrder::getMemberId, shopOrder.getMemberId());
        }
        if (shopOrder.getPayType() != null) {
            lqw.eq(ShopOrder::getPayType, shopOrder.getPayType());
        }
        if (shopOrder.getIsAfterSaleServiceProcessing() != null) {
            lqw.eq(ShopOrder::getPayType, shopOrder.getIsAfterSaleServiceProcessing());
        }
        try {
            if (StringUtils.isNotEmpty(shopOrder.getBeginTime())) {
                lqw.ge(ShopOrder::getCreateTime, DateUtils.truncate(DateUtils.parseDate(shopOrder.getBeginTime(), "yyyy-MM-dd"), Calendar.DATE));
            }
            if (StringUtils.isNotEmpty(shopOrder.getEndTime())) {
                lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(DateUtils.parseDate(shopOrder.getEndTime(), "yyyy-MM-dd"), Calendar.DATE));
            }
        } catch (Exception e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }

        lqw.orderByDesc(ShopOrder::getCreateTime);

        List<ShopOrder> list = this.orderService.list(lqw);
        Long queryDistributorId = shopOrder.getDistributorId();
        String distributorName = "";
        if (queryDistributorId != null) {
            ShopDistributor shopDistributor = this.getById(queryDistributorId);
            distributorName = shopDistributor.getName();
        }
        for (ShopOrder order : list) {
            order.setDistributorName(distributorName);
            if (order.getMemberId() != null) {
                order.setMemberPhone(shopMemberService.getById(order.getMemberId()).getPhone());
            }

            if (queryDistributorId != null) {
                ShopDistributor distributor = baseMapper.selectById(queryDistributorId);
                if (distributor != null) {
                    order.setDistributorName(distributor.getName());
                }
                if (order.getDistributorId() != null && order.getDistributorId() == queryDistributorId.longValue()) {
                    order.setDistributorRank(1);
                }
                if (order.getSecDistributorId() != null && order.getSecDistributorId() == queryDistributorId.longValue()) {
                    order.setDistributorRank(2);
                }
            }

            if (order.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode())
                    || order.getStatus().equals(OrderStatusEnum.SHIPPED.getCode())
                    || order.getStatus().equals(OrderStatusEnum.SUCCESS.getCode())
                    || order.getStatus().equals(OrderStatusEnum.RECEIVED.getCode())) {
                if (order.getSourceType() == SourceTypeEnum.OFFLINE.getCode().intValue()) {
                    if (order.getIsDailySettlement() == DailySettlementStatusEnum.Y.getCode().intValue()) {
                        this.setActualCommission(order);
                    }
                } else {
                    this.setActualCommission(order);
                }
            }
        }
        return list;
    }

    /**
     * 设置实际佣金
     */
    private void setActualCommission(ShopOrder order) {
        if (order.getRefundType() == null) {
            order.setActualRefund(order.getDistributorProfit());
            if (order.getSecondDistributorProfit() != null) {
                order.setSecondDistributorCommission(order.getSecondDistributorProfit());
            }
        } else if (order.getRefundType() == RefundTypeEnum.RETURN_PARTIAL.getCode().intValue()) {
            LambdaQueryWrapper<ShopOrderReturnApply> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(ShopOrderReturnApply::getOrderId, order.getId());
            lambdaQueryWrapper.eq(ShopOrderReturnApply::getMemberId, order.getMemberId());
            lambdaQueryWrapper.eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REFUND_SUCCESS.getCode());
            List<ShopOrderReturnApply> shopOrderReturnApplies = shopOrderRefundApplyService.list(lambdaQueryWrapper);
            if (shopOrderReturnApplies != null && shopOrderReturnApplies.size() > 0) {
                for (ShopOrderReturnApply shopOrderReturnApply : shopOrderReturnApplies) {
                    order.setReturnStatus(1);
                    if (shopOrderReturnApply.getRefundPercent() != null) {
                        BigDecimal refundPercent = BigDecimal.ONE.subtract(shopOrderReturnApply.getRefundPercent());

                        // 实际佣金（一级分销商）
                        BigDecimal actualRefund = refundPercent.multiply(order.getDistributorProfit()).setScale(2, RoundingMode.HALF_UP);
                        order.setActualRefund(actualRefund);

                        if (order.getSecondDistributorProfit() != null) {
                            // 实际佣金（二级分销商）
                            BigDecimal secondDistributorCommission = refundPercent.multiply(order.getSecondDistributorProfit()).setScale(2, RoundingMode.HALF_UP);
                            order.setSecondDistributorCommission(secondDistributorCommission);
                        }
                    }
                }
            }
        }
    }

    @Override
    public List<ShopOrder> getMemberOrderList(ShopOrder shopOrder) {
        LambdaQueryWrapper<ShopOrder> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopOrder::getDeleteStatus, 0);
        if (StringUtils.isNotBlank(shopOrder.getMemberUsername())) {
            lqw.like(ShopOrder::getMemberUsername, shopOrder.getMemberUsername());
        }
        if (shopOrder.getTotalAmount() != null) {
            lqw.like(ShopOrder::getTotalAmount, shopOrder.getTotalAmount());
        }
        if (shopOrder.getPayAmount() != null) {
            lqw.like(ShopOrder::getPayAmount, shopOrder.getPayAmount());
        }
        if (shopOrder.getFreightAmount() != null) {
            lqw.like(ShopOrder::getFreightAmount, shopOrder.getFreightAmount());
        }
        if (shopOrder.getPromotionAmount() != null) {
            lqw.like(ShopOrder::getPromotionAmount, shopOrder.getPromotionAmount());
        }
        if (shopOrder.getIntegrationAmount() != null) {
            lqw.like(ShopOrder::getIntegrationAmount, shopOrder.getIntegrationAmount());
        }
        if (shopOrder.getCouponAmount() != null) {
            lqw.like(ShopOrder::getCouponAmount, shopOrder.getCouponAmount());
        }
        if (shopOrder.getDiscountAmount() != null) {
            lqw.like(ShopOrder::getDiscountAmount, shopOrder.getDiscountAmount());
        }
        if (shopOrder.getPayType() != null) {
            lqw.like(ShopOrder::getPayType, shopOrder.getPayType());
        }
        if (shopOrder.getSourceType() != null) {
            lqw.eq(ShopOrder::getSourceType, shopOrder.getSourceType());
        }
        if (shopOrder.getStatus() != null) {
            lqw.eq(ShopOrder::getStatus, shopOrder.getStatus());
        }
        if (shopOrder.getOrderType() != null) {
            lqw.eq(ShopOrder::getOrderType, shopOrder.getOrderType());
        }
        if (StringUtils.isNotBlank(shopOrder.getDeliveryCompany())) {
            lqw.like(ShopOrder::getDeliveryCompany, shopOrder.getDeliveryCompany());
        }
        if (StringUtils.isNotBlank(shopOrder.getDeliverySn())) {
            lqw.like(ShopOrder::getDeliverySn, shopOrder.getDeliverySn());
        }
        if (shopOrder.getAutoConfirmDay() != null) {
            lqw.like(ShopOrder::getAutoConfirmDay, shopOrder.getAutoConfirmDay());
        }
        if (shopOrder.getIntegration() != null) {
            lqw.like(ShopOrder::getIntegration, shopOrder.getIntegration());
        }
        if (shopOrder.getGrowth() != null) {
            lqw.like(ShopOrder::getGrowth, shopOrder.getGrowth());
        }
        if (StringUtils.isNotBlank(shopOrder.getPromotionInfo())) {
            lqw.like(ShopOrder::getPromotionInfo, shopOrder.getPromotionInfo());
        }
        if (shopOrder.getBillType() != null) {
            lqw.like(ShopOrder::getBillType, shopOrder.getBillType());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillHeader())) {
            lqw.like(ShopOrder::getBillHeader, shopOrder.getBillHeader());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillContent())) {
            lqw.like(ShopOrder::getBillContent, shopOrder.getBillContent());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillReceiverPhone())) {
            lqw.like(ShopOrder::getBillReceiverPhone, shopOrder.getBillReceiverPhone());
        }
        if (StringUtils.isNotBlank(shopOrder.getBillReceiverEmail())) {
            lqw.like(ShopOrder::getBillReceiverEmail, shopOrder.getBillReceiverEmail());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverName())) {
            lqw.like(ShopOrder::getReceiverName, shopOrder.getReceiverName());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverPhone())) {
            lqw.like(ShopOrder::getReceiverPhone, shopOrder.getReceiverPhone());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverPostCode())) {
            lqw.like(ShopOrder::getReceiverPostCode, shopOrder.getReceiverPostCode());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverProvince())) {
            lqw.like(ShopOrder::getReceiverProvince, shopOrder.getReceiverProvince());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverCity())) {
            lqw.like(ShopOrder::getReceiverCity, shopOrder.getReceiverCity());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverRegion())) {
            lqw.like(ShopOrder::getReceiverRegion, shopOrder.getReceiverRegion());
        }
        if (StringUtils.isNotBlank(shopOrder.getReceiverDetailAddress())) {
            lqw.like(ShopOrder::getReceiverDetailAddress, shopOrder.getReceiverDetailAddress());
        }
        if (StringUtils.isNotBlank(shopOrder.getNote())) {
            lqw.like(ShopOrder::getNote, shopOrder.getNote());
        }
        if (shopOrder.getConfirmStatus() != null) {
            lqw.like(ShopOrder::getConfirmStatus, shopOrder.getConfirmStatus());
        }
        if (shopOrder.getGainIntegration() != null) {
            lqw.like(ShopOrder::getGainIntegration, shopOrder.getGainIntegration());
        }
        if (shopOrder.getOrderSn() != null) {
            lqw.like(ShopOrder::getOrderSn, shopOrder.getOrderSn());
        }
        if (shopOrder.getCreateTime() != null) {
            lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(shopOrder.getCreateTime(), Calendar.DATE));
            lqw.ge(ShopOrder::getCreateTime, DateUtils.truncate(shopOrder.getCreateTime(), Calendar.DATE));
        }
        if (shopOrder.getWarehouseType() != null) {
            lqw.eq(ShopOrder::getWarehouseType, shopOrder.getWarehouseType());
        }

        if (shopOrder.getDistributorId() != null) {
            lqw.and(QueryWrapper -> QueryWrapper
                    .eq(ShopOrder::getDistributorId, shopOrder.getDistributorId())
                    .or()
                    .eq(ShopOrder::getSecDistributorId, shopOrder.getDistributorId()));
        }

        if (shopOrder.getSettlementStatus() != null) {
            lqw.eq(ShopOrder::getSettlementStatus, shopOrder.getSettlementStatus());
        } else {
            lqw.in(ShopOrder::getSettlementStatus, Arrays.asList(0, 1));
        }
        if (shopOrder.getMemberId() != null) {
            lqw.eq(ShopOrder::getMemberId, shopOrder.getMemberId());
        }
        if (shopOrder.getPayType() != null) {
            lqw.eq(ShopOrder::getPayType, shopOrder.getPayType());
        }
        if (shopOrder.getIsAfterSaleServiceProcessing() != null) {
            lqw.eq(ShopOrder::getPayType, shopOrder.getIsAfterSaleServiceProcessing());
        }
        if (shopOrder.getCompleteTimeBegin() != null) {
            lqw.ge(ShopOrder::getCompleteTime, DateUtils.truncate(shopOrder.getCompleteTimeBegin(), Calendar.DATE));
        }
        if (shopOrder.getCompleteTimeEnd() != null) {
            lqw.lt(ShopOrder::getCompleteTime, DateUtils.ceiling(shopOrder.getCompleteTimeEnd(), Calendar.DATE));
        }
        try {
            if (StringUtils.isNotEmpty(shopOrder.getBeginTime())) {
                lqw.ge(ShopOrder::getCreateTime, DateUtils.truncate(DateUtils.parseDate(shopOrder.getBeginTime(), "yyyy-MM-dd"), Calendar.DATE));
            }
            if (StringUtils.isNotEmpty(shopOrder.getEndTime())) {
                lqw.lt(ShopOrder::getCreateTime, DateUtils.ceiling(DateUtils.parseDate(shopOrder.getEndTime(), "yyyy-MM-dd"), Calendar.DATE));
            }
        } catch (Exception e) {
            log.error(ExceptionUtils.getStackTrace(e));
        }

        lqw.orderByDesc(ShopOrder::getCreateTime);

        return this.orderService.list(lqw);
    }

    @Override
    public CommissionModel getCommissionModelByMemberId(Long id) {
        return baseMapper.selectCommissionModelByMemberId(id);
    }

    @Override
    public List<ShopDistributor> getSecDistributorList() {
        List<ShopOrder> list = shopOrderService.list(new LambdaQueryWrapper<ShopOrder>()
                .isNotNull(ShopOrder::getSecDistributorId)
                .ne(ShopOrder::getSecDistributorId, ""));
        List<Long> secDistributorIdList = new ArrayList<>();
        for (ShopOrder shopOrder : list) {
            if (!secDistributorIdList.contains(shopOrder.getSecDistributorId())) {
                secDistributorIdList.add(shopOrder.getSecDistributorId());
            }
        }
        if(!secDistributorIdList.isEmpty()){
            return baseMapper.getSecDistributorList(secDistributorIdList);
        }else {
            return null;
        }
    }

    @Override
    public Long getFranchiseeId(String code) {
        return baseMapper.getFranchiseeId(code);
    }

    @Override
    public Long getFranchiseeId(Long id) {
        return baseMapper.getFranchiseeIdSec(id);
    }

    @Override
    public List<ShopDistributor> getDistributorList() {
        return baseMapper.getDistributorList();
    }
}
