package com.ruoyi.shop.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.ShopAllianceRebateMonthlySettleModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class AllianceRebateMonthlySettleHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(AllianceRebateMonthlySettleHandler.class);

    private final IShopAllianceRebateMonthlySettleTotalService allianceRebateMonthlySettleTotalService;
    private final IShopAllianceRebateMonthlySettleService allianceRebateMonthlySettleService;
    private final IShopAllianceRebateMonthlySettleDetailService allianceRebateMonthlySettleDetailService;
    private final IErpAccountChangeHistoryService accountChangeHistoryService;
    private final IErpAccountService erpAccountService;
    private final IShopFranchiseeService franchiseeService;
    private final IShopAllianceRebateService allianceRebateService;
    private final IShopOrderService orderService;
    private final ISysConfigService sysConfigService;
    private final CommonHandler commonHandler;
    private final AccountChangeHandler accountChangeHandler;

    /**
     * 审核通过
     */
    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE)
    public void handleApproveTotal(List<ShopAllianceRebateMonthlySettle> settleList, Integer status) {

        // 获取：平台利润户
        ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
        if (platformProfitAccount == null) {
            throw new RuntimeException("找不到平台利润户");
        }

        // 更新过的账户会加到该map，该方法设置完才会更新，避免重新从数据库拿值覆盖已更新的值
        Map<Long, ErpAccount> allianceAccountMap = new HashMap<>();

        List<ErpAccount> needUpdateAccountList = new ArrayList<>();
        List<ErpAccountChangeHistory> needSaveHistoryList = new ArrayList<>();
//        List<ShopOrder> needUpdateOrderList = new ArrayList<>();
        List<ShopAllianceRebateMonthlySettle> needUpdateSettleList = new ArrayList<>();

        Integer allianceSettleStatus;
        for (ShopAllianceRebateMonthlySettle settle : settleList) {
            // 获取：加盟商账户
            ShopFranchisee franchisee = this.franchiseeService.getFranchiseeById(settle.getFranchiseeId());

            if (status == AllianceRebateMonthlySettleStatusEnum.SUCCESS.getCode().intValue()) {
                allianceSettleStatus = OrderAllianceSettleStatusEnum.SETTLED.getCode();
                settle.setStatus(AllianceRebateMonthlySettleStatusEnum.SUCCESS.getCode());

                if (franchisee == null) {
                    throw new RuntimeException("找不到加盟商");
                }
                ErpAccount allianceAccount = allianceAccountMap.get(franchisee.getMemberId());
                if (allianceAccount == null) {
                    allianceAccount = this.erpAccountService.getOne(new LambdaQueryWrapper<ErpAccount>().eq(ErpAccount::getMemberId, franchisee.getMemberId()));
                }
                if (allianceAccount == null) {
                    throw new RuntimeException("找不到加盟商账户");
                }

                // 账户流水 利润户出，加盟商账户进
                // ① 加盟商【结算】 利润户【支出】流水
                ErpAccountChangeHistory unfreezeDisburseRecord = this.accountChangeHandler.createRecord(platformProfitAccount, settle.getSettleAmountTotal().negate(),
                        SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.ALLIANCE_MONTHLY_SETTLE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                        settle.getSettleSn(), NeedUnFreezeEnum.NOT_NEED.getCode());
                needSaveHistoryList.add(unfreezeDisburseRecord);

                // ② 加盟商【结算】 加盟商户【收入】流水
                ErpAccountChangeHistory unfreezeDepositRecord = this.accountChangeHandler.createRecord(allianceAccount, settle.getSettleAmountTotal(),
                        SubAccountTypeEnum.AVAILABLE_BALANCE.getCode(), ProjectEnum.ALLIANCE_MONTHLY_SETTLE.getCode(), OriginalOrderTypeEnum.ORDER.getCode(),
                        settle.getSettleSn(), NeedUnFreezeEnum.NOT_NEED.getCode(), DistributorProfitStatusEnum.INCOME.getCode());
                needSaveHistoryList.add(unfreezeDepositRecord);

                allianceAccountMap.put(allianceAccount.getMemberId(), allianceAccount);
                needUpdateAccountList.add(allianceAccount);

            } else {
                allianceSettleStatus = OrderAllianceSettleStatusEnum.NOT_SETTLE.getCode();
                settle.setStatus(AllianceRebateMonthlySettleStatusEnum.REJECTED.getCode());
            }

            this.updateOrderList(settle, allianceSettleStatus, franchisee.getType());
            needUpdateSettleList.add(settle);
        }
        needUpdateAccountList.add(platformProfitAccount);

        // 持久化
        this.erpAccountService.updateBatchById(needUpdateAccountList);
        this.accountChangeHistoryService.saveBatch(needSaveHistoryList);
        this.allianceRebateMonthlySettleService.updateBatchById(needUpdateSettleList);

    }

    public void settle() {
        String yearAndMonth = CommonUtils.getLastMonth(this.getMonthOffset());
        Map<String, Date> dateMap = ErpCommonUtil.getMonthBeginEndDateMap(yearAndMonth);
        Date beginTime = dateMap.get("beginTime");
        Date endTime = dateMap.get("endTime");
        int settleMonth = Integer.parseInt(yearAndMonth.replaceAll("-", ""));
        this.settle(settleMonth, beginTime, endTime, null);
    }

    /**
     * 再次结算
     */
    public void settleAgain(ShopAllianceRebateMonthlySettleTotal oldSettleTotal) {
        this.settle(oldSettleTotal.getSettleMonth(), oldSettleTotal.getSettleTimeBegin(), oldSettleTotal.getSettleTimeEnd(), oldSettleTotal);
    }

    /**
     * 结算
     */
    public void settle(int settleMonth, Date beginTime, Date endTime, ShopAllianceRebateMonthlySettleTotal oldSettleTotal) {
        List<ShopAllianceRebateMonthlySettle> monthlySettleList = this.allianceRebateMonthlySettleService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettle>()
                .eq(ShopAllianceRebateMonthlySettle::getStatus, AllianceRebateMonthlySettleStatusEnum.WAITING_APPROVE.getCode())
                .eq(ShopAllianceRebateMonthlySettle::getSettleMonth, settleMonth));

        if (monthlySettleList == null || monthlySettleList.size() == 0) {
            List<ShopFranchisee> franchiseeList = this.franchiseeService.list(new LambdaQueryWrapper<ShopFranchisee>()
                    .eq(ShopFranchisee::getAuditStatus, ActivityAuditStatusEnums.approved.getCode())
                    .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode())
                    .eq(ShopFranchisee::getStatus, CommonStatus.OK.getCode()));

            if (franchiseeList != null && franchiseeList.size() > 0) {
                // 构建【总供应商结算单】
                ShopAllianceRebateMonthlySettleTotal settleTotal = new ShopAllianceRebateMonthlySettleTotal();
                Date now = new Date();
                settleTotal.setSettleSn(DateFormatUtils.format(now, "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(3));
                settleTotal.setCreateTime(now);
                settleTotal.setSettleMonth(settleMonth);
                settleTotal.setSettleTimeBegin(beginTime);
                settleTotal.setSettleTimeEnd(endTime);
                settleTotal.setStatus(AllianceRebateMonthlySettleStatusEnum.WAITING_APPROVE.getCode());
                this.allianceRebateMonthlySettleTotalService.save(settleTotal);

                // 有值则为【再次结算】
                if (oldSettleTotal != null) {
                    oldSettleTotal.setNewSettleSn(settleTotal.getSettleSn());
                    this.allianceRebateMonthlySettleTotalService.updateById(oldSettleTotal);
                }

                BigDecimal settleAmountTotal = BigDecimal.ZERO;
                BigDecimal amountTotal = BigDecimal.ZERO;
                List<ShopAllianceRebate> allianceRebateList = this.allianceRebateService.list(new LambdaQueryWrapper<ShopAllianceRebate>().orderByAsc(ShopAllianceRebate::getRank));
                ShopAllianceRebateMonthlySettle settle;
                boolean isAllNull = true;
                int approvalRefundDay = this.commonHandler.getApprovalRefundDay(true);
                for (ShopFranchisee franchisee : franchiseeList) {
                    // 结算
                    settle = this.handleSettle(settleTotal.getId(), allianceRebateList, franchisee, settleMonth, beginTime, endTime, approvalRefundDay);
                    if (settle != null) {
                        isAllNull = false;
                        settleAmountTotal = settleAmountTotal.add(settle.getSettleAmountTotal());
                        amountTotal = amountTotal.add(settle.getAmountTotal());
                    }
                }

                if (isAllNull) {
                    this.allianceRebateMonthlySettleTotalService.removeById(settleTotal);
                    throw new RuntimeException("无加盟商需结算");
                } else {
                    // 更新总清算金额
                    settleTotal.setSettleAmountTotal(settleAmountTotal);
                    settleTotal.setAmountTotal(amountTotal);
                    this.allianceRebateMonthlySettleTotalService.updateById(settleTotal);
                }

            }
        } else {
            throw new RuntimeException("无加盟商需结算");
        }
    }

    private int getMonthOffset() {
        int monthOffset = -1;
        String monthOffsetString = sysConfigService.getConfigValueByConfigKey("alliance.settle.month.setting");
        if (StringUtils.isNotBlank(monthOffsetString)) {
            try {
                monthOffset = Integer.parseInt(monthOffsetString.trim());
            } catch (Exception e) {
                e.printStackTrace();
                return -1;
            }
        }
        return monthOffset;
    }

    /**
     * 结算处理
     */
    public ShopAllianceRebateMonthlySettle handleSettle(Long settleTotalId, List<ShopAllianceRebate> allianceRebateList, ShopFranchisee franchisee, int settleMonth, Date beginTime, Date endTime, int approvalRefundDay) {
        //TODO 2022/3/31  10:13 bo 加盟商月结算处理
        List<ShopAllianceRebateMonthlySettleModel> settleModelList = this.allianceRebateMonthlySettleService
                .getMonthlySettleModelList(franchisee.getParentId(), franchisee.getId(), franchisee.getType(),
                        franchisee.getUrbanDistrictId(), beginTime, endTime);

        if (settleModelList != null && settleModelList.size() > 0) {

            // ① 构建加盟商结算单
            Date now = new Date();
            ShopAllianceRebateMonthlySettle settle = new ShopAllianceRebateMonthlySettle();
            settle.setAllianceRebateMonthlySettleTotalId(settleTotalId);
            settle.setFranchiseeId(franchisee.getId());
            settle.setSettleSn(DateFormatUtils.format(now, "yyyyMMddHHmmssSSS") + RandomStringUtils.randomNumeric(3));
            settle.setCreateTime(now);
            settle.setSettleMonth(settleMonth);
            settle.setSettleTimeBegin(beginTime);
            settle.setSettleTimeEnd(endTime);
            settle.setStatus(AllianceRebateMonthlySettleStatusEnum.WAITING_APPROVE.getCode());
            this.allianceRebateMonthlySettleService.save(settle);

            BigDecimal amountTotal = BigDecimal.ZERO;
            ShopAllianceRebateMonthlySettleDetail settleDetail;
            List<ShopAllianceRebateMonthlySettleDetail> settleDetailList = new ArrayList<>();
            List<Long> needUpdateIdList = new ArrayList<>();
            for (ShopAllianceRebateMonthlySettleModel settleModel : settleModelList) {
                if (this.isNeedSettle(settleModel.getOrderStatus(), settleModel.getIsDailySettlement(), settleModel.getSourceType())) {
                    BigDecimal settleAmount = settleModel.getPayAmount();
                    if (settleModel.getReturnAmount() != null && settleModel.getReturnStatus() == RefundStatusEnum.REFUND_SUCCESS.getCode()) {
                        settleAmount = settleAmount.subtract(settleModel.getReturnAmount());
                    }
                    amountTotal = amountTotal.add(settleAmount);
                    // ② 构建详情
                    settleDetail = new ShopAllianceRebateMonthlySettleDetail();
                    settleDetail.setAllianceRebateMonthlySettleId(settle.getId());
                    settleDetail.setFranchiseeId(franchisee.getId());
                    settleDetail.setOrderId(settleModel.getOrderId());
                    settleDetail.setCreateTime(new Date());
                    settleDetail.setAllianceRebateMonthlySettleTotalId(settleTotalId);
                    settleDetailList.add(settleDetail);

                    needUpdateIdList.add(settleModel.getOrderId());
                }
            }
            settle.setAmountTotal(amountTotal);

            Map<String, Object> resultMap = this.calculateRebate(allianceRebateList, amountTotal);
            if ((boolean) resultMap.get("isNeedSettle")) {
                // ③ 更新结算金额
                settle.setSettleAmountTotal((BigDecimal) resultMap.get("settleAmount"));
                ShopAllianceRebate allianceRebate = (ShopAllianceRebate) resultMap.get("allianceRebate");
                settle.setSaleAmountFrom(allianceRebate.getSaleAmountFrom());
                settle.setSaleAmountTo(allianceRebate.getSaleAmountTo());
                settle.setBaseProfitPercent(allianceRebate.getBaseProfitPercent());
                settle.setSuperProfitPercent(allianceRebate.getSuperProfitPercent());
                this.allianceRebateMonthlySettleService.updateById(settle);

                // ④ 持久化详情
                if (settleModelList.size() > 0) {
                    this.allianceRebateMonthlySettleDetailService.saveBatch(settleDetailList);
                }

                // ⑤ 更新【订单加盟商清算状态】为待结算
                if (needUpdateIdList.size() > 0) {
                    List<ShopOrder> orderList = this.orderService.listByIds(needUpdateIdList);
                    for (ShopOrder o : orderList) {
                        if (franchisee.getType() == FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().intValue()
                                || franchisee.getType() == FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().intValue()) {
                            o.setAllianceSettleStatus(OrderAllianceSettleStatusEnum.WAITING_SETTLE.getCode());
                        }
                        if (franchisee.getType() == FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().intValue()) {
                            o.setAllianceSettleStatusDistrict(OrderAllianceSettleStatusEnum.WAITING_SETTLE.getCode());
                        }
                        if (franchisee.getType() == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
                            o.setAllianceSettleStatusProvince(OrderAllianceSettleStatusEnum.WAITING_SETTLE.getCode());
                        }
                    }
                    this.orderService.updateBatchById(orderList);
                }
            } else {
                // 金额不足，不需要结算则删除结算单
                this.allianceRebateMonthlySettleService.removeById(settle);
                return null;
            }

            return settle;
        }
        return null;
    }

    private boolean isNeedSettle(Integer orderStatus, Integer isDailySettlement, Integer sourceType) {
        if (orderStatus == OrderStatusEnum.RECEIVED.getCode().intValue()
                || orderStatus == OrderStatusEnum.SUCCESS.getCode().intValue()
                || orderStatus == OrderStatusEnum.PAYMENTED.getCode().intValue()) {
            if (sourceType == SourceTypeEnum.OFFLINE.getCode().intValue()) {
                if (isDailySettlement == DailySettlementStatusEnum.Y.getCode().intValue() && orderStatus == OrderStatusEnum.SUCCESS.getCode().intValue()) {
                    return true;
                }
            } else {
                return true;
            }
        }
        return false;
    }

    private Map<String, Object> calculateRebate(List<ShopAllianceRebate> allianceRebateList, BigDecimal amount) {
        Map<String, Object> resultMap = new HashMap<>();

        boolean isNeedSettle = false;
        for (ShopAllianceRebate allianceRebate : allianceRebateList) {
            if (allianceRebate.getSaleAmountTo() == null) {
                allianceRebate.setSaleAmountTo(new BigDecimal("100000000000"));
            }
            if (amount.compareTo(allianceRebate.getSaleAmountFrom()) >= 0 && amount.compareTo(allianceRebate.getSaleAmountTo()) < 0) {
                isNeedSettle = true;
                resultMap.put("allianceRebate", allianceRebate);

                BigDecimal baseAmount = allianceRebate.getSaleAmountFrom();
                BigDecimal overAmount = amount.subtract(baseAmount);

                BigDecimal settleBaseAmount = baseAmount.multiply(allianceRebate.getBaseProfitPercent().divide(new BigDecimal(100), 15, RoundingMode.HALF_UP));
                BigDecimal settleOverAmount = overAmount.multiply(allianceRebate.getSuperProfitPercent().divide(new BigDecimal(100), 15, RoundingMode.HALF_UP));

                resultMap.put("settleAmount", settleBaseAmount.add(settleOverAmount).setScale(2, RoundingMode.HALF_UP));
                break;
            }
        }

        resultMap.put("isNeedSettle", isNeedSettle);
        return resultMap;
    }

    /**
     * 更新订单的 加盟商清算状态
     */
    private void updateOrderList(ShopAllianceRebateMonthlySettle settle, Integer allianceSettleStatus, Integer franchiseeType) {
        List<ShopOrder> orderList = new ArrayList<>();
        List<ShopAllianceRebateMonthlySettleDetail> settleDetailList = this.allianceRebateMonthlySettleDetailService.list(new LambdaQueryWrapper<ShopAllianceRebateMonthlySettleDetail>().eq(ShopAllianceRebateMonthlySettleDetail::getAllianceRebateMonthlySettleId, settle.getId()));
        List<Long> orderIdList = new ArrayList<>();
        if (settleDetailList != null && settleDetailList.size() > 0) {
            for (ShopAllianceRebateMonthlySettleDetail d : settleDetailList) {
                orderIdList.add(d.getOrderId());
            }
        }
        if (orderIdList.size() > 0) {
            orderList = this.orderService.listByIds(orderIdList);
            for (ShopOrder o : orderList) {
                if (franchiseeType == FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().intValue()
                        || franchiseeType == FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().intValue()) {
                    o.setAllianceSettleStatus(allianceSettleStatus);
                }
                if (franchiseeType == FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().intValue()) {
                    o.setAllianceSettleStatusDistrict(allianceSettleStatus);
                }
                if (franchiseeType == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
                    o.setAllianceSettleStatusProvince(allianceSettleStatus);
                }
            }
        }
        if (orderList.size() > 0) {
            this.orderService.updateBatchById(orderList);
        }
    }

}
