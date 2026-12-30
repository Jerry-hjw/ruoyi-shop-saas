package com.ruoyi.quartz.task;

import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import com.ruoyi.model.ErpPurchasePaymentPlanModel;
import com.ruoyi.erp.service.IErpPurchaseOrderDetailService;
import com.ruoyi.erp.service.IErpPurchasePaymentPlanService;
import com.ruoyi.shop.tools.SendEmailTools;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author: genlin.Li
 * @create: 2023-03-13 18:26
 **/
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ErpPurchasePaymentEmailTask")
public class ErpPurchasePaymentEmailTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(ErpPurchasePaymentEmailTask.class);

    private final SendEmailTools emailTools;

    private final IErpPurchasePaymentPlanService erpPurchasePaymentPlanService;

    private final ISysConfigService sysConfigService;

    private final IErpPurchaseOrderDetailService erpPurchaseOrderDetailService;

    /**
     * 定时发送邮件通知财务
     */
    public void sendEmailToFinanceEmail() {
        LOGGER.info("=============sendEmailToFinanceEmail Task begin===================");
        Calendar now = Calendar.getInstance();
        now.add(Calendar.DAY_OF_YEAR, Integer.valueOf(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_NOTIFICATION_OF_PURCHASEPAYMENT_DAY)));
        Date time = now.getTime();
        ErpPurchasePaymentPlanModel queryForm = new ErpPurchasePaymentPlanModel();
        queryForm.setPlanPayTimeBegin(time);
        queryForm.setPlanPayTimeEnd(time);
        List<ErpPurchasePaymentPlanModel> purchasePlanList = erpPurchasePaymentPlanService.getPurchasePlanList(queryForm);
        Map<String, Object> map;
        List<ErpPurchaseOrderDetail> detailList;
        BigDecimal totalAmount;
        SimpleDateFormat sdf = new SimpleDateFormat ("yyyy-MM-dd");
        String date;
        DecimalFormat decimalFormat = new DecimalFormat("###,###.00");
        for (ErpPurchasePaymentPlanModel model : purchasePlanList) {
            map = new HashMap<>(6);
            map.put("purchaseOrderId", model.getPurchaseOrderId());
            map.put("paymentPlanId", model.getId());
            //总交易金额
             detailList = erpPurchaseOrderDetailService.getPurchaseDetail(model.getPurchaseOrderId());
             totalAmount = detailList.stream().map(i ->
                            i.getPurchasePrice().multiply(new BigDecimal(i.getPurchaseQuantity())).setScale(2, RoundingMode.HALF_UP))
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            map.put("totalAmount", decimalFormat.format(totalAmount)+" "+model.getCurrency());
            map.put("payAmount", decimalFormat.format(model.getPayAmount())+" "+model.getCurrency());
            date = sdf.format(model.getPlanPayDate());
           map.put("planPayDate",date);
            emailTools.sendFinanceEmail(map);
        }
        LOGGER.info("=============sendEmailToFinanceEmail Task end===================");
    }
}
