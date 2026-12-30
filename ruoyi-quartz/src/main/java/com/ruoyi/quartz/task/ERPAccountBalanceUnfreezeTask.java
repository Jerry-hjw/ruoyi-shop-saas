//package com.ruoyi.quartz.task;
//
//import com.ruoyi.common.enums.NeedUnFreezeEnum;
//import com.ruoyi.common.enums.OrderSettingEnums;
//import com.ruoyi.model.domain.ErpAccountChangeHistory;
//import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
//import com.ruoyi.shop.common.enums.OrderSettlementStatusEnum;
//import com.ruoyi.shop.common.enums.OrderStatusEnum;
//import com.ruoyi.shop.domain.ShopOrder;
//import com.ruoyi.shop.handler.AccountChangeHandler;
//import com.ruoyi.shop.service.IShopOrderService;
//import com.ruoyi.system.service.ISysConfigService;
//import lombok.RequiredArgsConstructor;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.time.DateUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.Date;
//import java.util.List;
//
///**
// * 分銷商佣金解凍
// * ① 查出所有需要解冻的流水记录
// * ② 根据流水记录的原始单编号获取响应订单，并判断该订单是否超过所设置的可退款日期
// *      a) 超过：
// *              1、将分销商的冻结金额转到可用金额，所转金额为流水记录的分润
// *              2、将对应流水的 是否需要解冻状态设为 false
// */
//@RequiredArgsConstructor(onConstructor_ = @Autowired)
//@Component("ERPAccountBalanceUnfreezeTask")
//public class ERPAccountBalanceUnfreezeTask {
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(ERPAccountBalanceUnfreezeTask.class);
//
//    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
//    private final ISysConfigService sysConfigService;
//    private final IShopOrderService orderService;
//    private final AccountChangeHandler accountChangeHandler;
//
//    public void accountBalanceUnfreeze() {
//        LOGGER.info("----------------------------------- ERPAccountBalanceUnfreezeTask BEGIN -----------------------------------");
//
//        String approvalRefundDayString = this.sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode());
//        int approvalRefundDay;
//        if (StringUtils.isNotBlank(approvalRefundDayString)) {
//            approvalRefundDay = Integer.parseInt(approvalRefundDayString.trim());
//        } else {
//            LOGGER.error("----------------------------------- 找不到已設置的可退款時間，已自动设为 3 天");
//            approvalRefundDay = 3;
//        }
//
//        ErpAccountChangeHistory queryForm = new ErpAccountChangeHistory();
//        queryForm.setIsNeedUnfreeze(NeedUnFreezeEnum.NEED.getCode());
//        List<ErpAccountChangeHistory> needUnfreezeList = this.erpAccountChangeHistoryService.getErpAccountChangeHistoryList(queryForm);
//
//        Date now = new Date();
//        for (ErpAccountChangeHistory record : needUnfreezeList) {
//
//            ShopOrder order = this.orderService.getByOrderSn(record.getOriginalNo());
//            if (order == null) {
//                LOGGER.warn("----------------------------------- 找不到订单，原始单号为：" + record.getOriginalNo());
//                continue;
//            }
//
//            if (order.getStatus() == OrderStatusEnum.SUCCESS.getCode().intValue() && order.getReceiveTime() != null) {
//                Date targetDate = DateUtils.addDays(order.getReceiveTime(), approvalRefundDay);
//                // 判断当前日期是否在 确认收货日期 + 可退款天数 的后面
//                if (now.after(targetDate)) {
//                    // ① 解冻
//                    this.accountChangeHandler.unfreeze(record);
//
//                    // ② 结算状态设为：已结算
//                    order.setSettlementStatus(OrderSettlementStatusEnum.SETTLED.getCode());
//                    this.orderService.updateById(order);
//                }
//            }
//        }
//
//        LOGGER.info("----------------------------------- ERPAccountBalanceUnfreezeTask END -----------------------------------");
//    }
//
//}
