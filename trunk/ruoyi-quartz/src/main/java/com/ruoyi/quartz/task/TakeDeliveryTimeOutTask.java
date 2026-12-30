package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.common.enums.InventoryOutStatusEnum;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.tools.TakeDeliveryTools;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component("TakeDeliveryTimeOutTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TakeDeliveryTimeOutTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(TakeDeliveryTimeOutTask.class);

    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
//    private final ISysConfigService sysConfigService;
//    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final TakeDeliveryTools takeDeliveryTools;

    public void takeDeliveryTimeOut() {

        LOGGER.info("====================takeDeliveryTimeOut begin==========================");

        List<ErpTakeDeliveryRecord> takeDeliveryRecordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                .eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode())
                .eq(ErpTakeDeliveryRecord::getStockOutStatus, InventoryOutStatusEnum.OUT_OF_STOCK.getCode()));
//        int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_invalid));
        for (ErpTakeDeliveryRecord takeDeliveryRecord : takeDeliveryRecordList) {
            if (takeDeliveryRecord.getExpectDeliveryTime() != null) {
//                if (takeDeliveryRecord.getExpectDeliveryTime().compareTo(DateUtils.addHours(new Date(), -hour)) < 0) {
//                    takeDeliveryRecord.setStatus(TakeDeliveryStatusEnums.CANCELLED.getCode());
//                    shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
//                    shopTakeDeliveryItemService.updateByPickUpId(takeDeliveryRecord.getId(), TakeDeliveryStatusEnums.CANCELLED.getCode());
//                    //自提订单取消发送邮件给管理员
//                    takeDeliveryTools.sendEmailByCancel(takeDeliveryRecord);
//                }
                //改成判断预计提货时间的当天23：59：:59秒失效
                if (DateUtils.ceiling(takeDeliveryRecord.getExpectDeliveryTime(), Calendar.DATE).compareTo(new Date()) < 0) {
//                    takeDeliveryRecord.setStatus(TakeDeliveryStatusEnums.CANCELLED.getCode());
//                    shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
//                    shopTakeDeliveryItemService.updateByPickUpId(takeDeliveryRecord.getId(), TakeDeliveryStatusEnums.CANCELLED.getCode());
//                    //自提订单取消发送邮件给管理员
//                    takeDeliveryTools.sendEmailByCancel(takeDeliveryRecord);
                    takeDeliveryTools.cancelTakeDelivery(takeDeliveryRecord);

                }
            }
        }
        LOGGER.info("====================takeDeliveryTimeOut begin==========================");
    }
}
