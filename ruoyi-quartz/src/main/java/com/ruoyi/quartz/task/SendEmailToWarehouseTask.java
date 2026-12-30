package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.EmailStatus;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.erp.common.enums.InventoryOutStatusEnum;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.tools.TakeDeliveryTools;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysEmailDetailRecordService;
import com.ruoyi.system.service.ISysEmailRecordService;
import com.ruoyi.system.template.SendEmailTemplate;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component("SendEmailToWarehouseTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SendEmailToWarehouseTask {

    private static Logger LOGGER = LoggerFactory.getLogger(SendEmailToWarehouseTask.class);

    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final SendEmailTemplate sendEmailTemplate;
    private final ISysEmailRecordService sysEmailRecordService;
    private final ISysEmailDetailRecordService sysEmailDetailRecordService;
    private final ISysConfigService sysConfigService;
    private final IShopOrderService shopOrderService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IErpWarehouseService erpWarehouseService;
    private final TakeDeliveryTools takeDeliveryTools;
    private final AsyncHandler asyncHandler;

    public void sendEmailToWarehouse() {

        LOGGER.info("====================sendEmailToWarehouse begin==========================");

        List<ErpTakeDeliveryRecord> takeDeliveryRecordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                .eq(ErpTakeDeliveryRecord :: getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode())
                .eq(ErpTakeDeliveryRecord :: getStockOutStatus, InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode()));
        for (ErpTakeDeliveryRecord deliveryRecord : takeDeliveryRecordList) {
            if (deliveryRecord.getExpectDeliveryTime() != null) {
                int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_OUT));
                if (DateUtils.addHours(new Date(), hour).compareTo(deliveryRecord.getExpectDeliveryTime()) <= 0) {
                    ShopOrder order = shopOrderService.getById(deliveryRecord.getOrderId());
                    ErpWarehouse warehouse = erpWarehouseService.getById(order.getWarehouseId());
                    SysEmailRecord emailRecord = sysEmailRecordService.getOne(new LambdaQueryWrapper<SysEmailRecord>()
                            .eq(SysEmailRecord :: getNumber, deliveryRecord.getId().toString())
                            .in(SysEmailRecord :: getStatus, Arrays.asList(EmailStatus.SUCCESS.getCode(), EmailStatus.PART_BE_SENDED.getCode())));
                    if (StringUtils.isNotEmpty(warehouse.getEmail()) && emailRecord == null) {
                        takeDeliveryTools.sendEmailByOut(deliveryRecord,order, warehouse.getEmail());
                    }
                }
            }
        }

        LOGGER.info("====================sendEmailToWarehouse end==========================");
    }

}
