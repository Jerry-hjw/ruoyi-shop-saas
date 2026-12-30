package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.ErpSupplierMonthlySettleStatusEnum;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleDetailService;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleService;
import com.ruoyi.erp.service.IErpSupplierService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.shop.handler.SupplierMonthlySettleHandler;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author haojun.wu
 */
@Component("SupplierMonthlySettleTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SupplierMonthlySettleTask {

    private static final Logger log = LoggerFactory.getLogger(SupplierMonthlySettleTask.class);

    private final IErpSupplierService supplierService;
    private final IErpSupplierMonthlySettleService supplierMonthlySettleService;
    private final IErpSupplierMonthlySettleDetailService supplierMonthlySettleDetailService;
    private final IErpWarehouseProductsService warehouseProductsService;
    private final ISysConfigService sysConfigService;
    private final SupplierMonthlySettleHandler supplierMonthlySettleHandler;

    public void supplierMonthlySettleHandle() {
        log.info("==================== supplierMonthlySettleHandle begin ==========================");

        String yearAndMonth = CommonUtils.getLastMonth(this.getMonthOffset());
        Map<String, Date> dateMap = ErpCommonUtil.getMonthBeginEndDateMap(yearAndMonth);
        Date beginTime = dateMap.get("beginTime");
        Date endTime = dateMap.get("endTime");
        int settleMonth = Integer.parseInt(yearAndMonth.replaceAll("-", ""));

        List<ErpSupplierMonthlySettle> historySettleList = this.supplierMonthlySettleService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettle>().eq(ErpSupplierMonthlySettle::getSettleMonth, settleMonth));
        if (historySettleList == null || historySettleList.size() == 0) {
            List<ErpSupplier> supplierList = this.supplierService.list(new LambdaQueryWrapper<ErpSupplier>().eq(ErpSupplier::getStatus, 1));

            // ① 清算单品
            if (supplierList != null && supplierList.size() > 0) {
                for (ErpSupplier supplier : supplierList) {
                    this.supplierMonthlySettleHandler.settleSingle(supplier.getId(), settleMonth, beginTime, endTime);
                }
            }

            // ② 清算套装
            this.supplierMonthlySettleHandler.settleCombine(supplierList, null, settleMonth, beginTime, endTime);

            // ③ 计算总清算金额
            List<ErpSupplierMonthlySettle> settleList = this.supplierMonthlySettleService.list(new LambdaQueryWrapper<ErpSupplierMonthlySettle>()
                    .eq(ErpSupplierMonthlySettle::getSettleMonth, settleMonth)
                    .ne(ErpSupplierMonthlySettle::getStatus, ErpSupplierMonthlySettleStatusEnum.REJECTED.getCode())
            );
            if (settleList != null && settleList.size() > 0) {
                for (ErpSupplierMonthlySettle settle : settleList) {
                    this.supplierMonthlySettleHandler.setTotalSettleAmount(settle);
                }
            }
        } else {
            log.info("==================== 已清算 ==========================月份：" + settleMonth);
        }

        log.info("==================== supplierMonthlySettleHandle end ==========================");
    }

    public static void main(String[] a) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, -1);
        Date d = c.getTime();
        c.clear();
        Date beginTime = DateUtils.truncate(d, Calendar.MONTH);
        Date endTime = DateUtils.ceiling(d, Calendar.MONTH);

        System.out.println();
    }

    private int getMonthOffset() {
        int monthOffset = -1;
        String monthOffsetString = sysConfigService.getConfigValueByConfigKey("supplier.settle.month.setting");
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

}
















