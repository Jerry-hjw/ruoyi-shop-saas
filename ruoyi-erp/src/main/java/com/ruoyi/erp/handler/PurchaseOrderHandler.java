package com.ruoyi.erp.handler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderPayStatusEnum;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderPaymentStatus;
import com.ruoyi.model.domain.ErpPurchaseOrder;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import com.ruoyi.model.domain.ErpPurchaseOrderPayment;
import com.ruoyi.erp.service.IErpPurchaseOrderDetailService;
import com.ruoyi.erp.service.IErpPurchaseOrderPaymentService;
import com.ruoyi.erp.service.IErpPurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * 采购单 handler
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class PurchaseOrderHandler extends Handler {

    private final Logger logger = LoggerFactory.getLogger(PurchaseOrderHandler.class);

    private final IErpPurchaseOrderService purchaseOrderService;
    private final IErpPurchaseOrderDetailService purchaseOrderDetailService;
    private final IErpPurchaseOrderPaymentService purchaseOrderPaymentService;

    public void updatePurchaseOrderPaymentStatus(Long purchaseOrderPaymentId, Integer status, Long operatorId) {

        // ① 更新付款状态
        ErpPurchaseOrderPayment purchaseOrderPayment = this.purchaseOrderPaymentService.getById(purchaseOrderPaymentId);
        purchaseOrderPayment.setStatus(status);
        purchaseOrderPayment.setApprover(operatorId);
        if (ErpPurchaseOrderPaymentStatus.COMPLETE.getCode().equals(status)) {
            purchaseOrderPayment.setCompleteTime(new Date());
        } else {
            purchaseOrderPayment.setApproveTime(new Date());
        }
        this.purchaseOrderPaymentService.updateById(purchaseOrderPayment);

        // ② 更新采购单支付状态
        ErpPurchaseOrder purchaseOrder = this.purchaseOrderService.getById(purchaseOrderPayment.getPurchaseOrderId());

        if (status == ErpPurchaseOrderPaymentStatus.APPROVED.getCode().intValue()
                || status == ErpPurchaseOrderPaymentStatus.CANCEL.getCode().intValue()) {
            this.approveHandle(purchaseOrder);
        }

        if (status == ErpPurchaseOrderPaymentStatus.COMPLETE.getCode().intValue()) {
            this.successHandle(purchaseOrder);
        }

    }

    /**
     * 审核通过处理
     */
    private void approveHandle(ErpPurchaseOrder purchaseOrder) {
        List<ErpPurchaseOrderPayment> payingList = this.purchaseOrderPaymentService.list(new LambdaQueryWrapper<ErpPurchaseOrderPayment>()
                .eq(ErpPurchaseOrderPayment::getPurchaseOrderId, purchaseOrder.getId())
                .eq(ErpPurchaseOrderPayment::getStatus, ErpPurchaseOrderPaymentStatus.APPROVED.getCode())
        );
        List<ErpPurchaseOrderPayment> successList = this.purchaseOrderPaymentService.list(new LambdaQueryWrapper<ErpPurchaseOrderPayment>()
                .eq(ErpPurchaseOrderPayment::getPurchaseOrderId, purchaseOrder.getId())
                .eq(ErpPurchaseOrderPayment::getStatus, ErpPurchaseOrderPaymentStatus.COMPLETE.getCode())
        );
        if ((payingList != null && payingList.size() > 0) || (successList != null && successList.size() > 0)) {
            purchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.PAYING.getCode());
        } else {
            purchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.WAITING_TO_PAY.getCode());
        }
        this.purchaseOrderService.updateById(purchaseOrder);
    }

    /**
     * 完成处理
     */
    private void successHandle(ErpPurchaseOrder purchaseOrder) {
        BigDecimal needPayTotalAmount = this.getNeedPayTotalAmount(purchaseOrder.getId());
        BigDecimal payedAmountTotal = BigDecimal.ZERO;
        BigDecimal defaultPayedAmountTotal = BigDecimal.ZERO;

        List<ErpPurchaseOrderPayment> successList = this.purchaseOrderPaymentService.list(new LambdaQueryWrapper<ErpPurchaseOrderPayment>()
                .eq(ErpPurchaseOrderPayment::getPurchaseOrderId, purchaseOrder.getId())
                .eq(ErpPurchaseOrderPayment::getStatus, ErpPurchaseOrderPaymentStatus.COMPLETE.getCode())
        );
        if (successList != null && successList.size() > 0) {
            for (ErpPurchaseOrderPayment o : successList) {
                payedAmountTotal = payedAmountTotal.add(o.getAmount());
                defaultPayedAmountTotal = defaultPayedAmountTotal.add(o.getDefaultAmount());
            }
            if (needPayTotalAmount.subtract(payedAmountTotal).compareTo(BigDecimal.ONE) <= 0) {
                purchaseOrder.setPayStatus(ErpPurchaseOrderPayStatusEnum.COMPLETE.getCode());

                // 更新实际汇率
                BigDecimal actualExchangeRate = BigDecimal.ZERO;
                if (payedAmountTotal.signum() > 0 && defaultPayedAmountTotal.signum() > 0) {
                    actualExchangeRate = defaultPayedAmountTotal.divide(payedAmountTotal, 6, RoundingMode.HALF_UP);
                }
                purchaseOrder.setActualExchangeRate(actualExchangeRate);

                //TODO 根据实际汇率，重新计算采购单价
               /* List<ErpPurchaseOrderDetail> purchaseOrderDetailList = this.purchaseOrderDetailService
                        .list(new LambdaQueryWrapper<ErpPurchaseOrderDetail>().eq(ErpPurchaseOrderDetail::getPurchaseId, purchaseOrder.getId()));
                if (purchaseOrderDetailList != null && purchaseOrderDetailList.size() > 0) {
                    for (ErpPurchaseOrderDetail detail : purchaseOrderDetailList) {
                        detail.setPrice(detail.getPurchasePrice().multiply(actualExchangeRate).setScale(2, RoundingMode.HALF_UP));
                    }
                }
                this.purchaseOrderDetailService.updateBatchById(purchaseOrderDetailList);*/

            }

            this.purchaseOrderService.updateById(purchaseOrder);
        }

    }

    private BigDecimal getNeedPayTotalAmount(Long purchaseOrderId) {
        BigDecimal needPayTotalAmount = BigDecimal.ZERO;
        List<ErpPurchaseOrderDetail> detailList = this.purchaseOrderDetailService.list(new LambdaQueryWrapper<ErpPurchaseOrderDetail>().eq(ErpPurchaseOrderDetail::getPurchaseId, purchaseOrderId));
        if (detailList != null && detailList.size() > 0) {
            for (ErpPurchaseOrderDetail d : detailList) {
                needPayTotalAmount = needPayTotalAmount.add(new BigDecimal(d.getPurchaseQuantity()).multiply(d.getPurchasePrice()));
            }
        }
        return needPayTotalAmount.setScale(2, RoundingMode.HALF_UP);
    }

}
