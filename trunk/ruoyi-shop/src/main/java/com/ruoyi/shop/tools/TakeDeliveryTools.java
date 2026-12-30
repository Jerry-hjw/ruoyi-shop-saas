package com.ruoyi.shop.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.EmailDetailStatus;
import com.ruoyi.common.enums.EmailStatus;
import com.ruoyi.common.enums.EmailType;
import com.ruoyi.erp.common.enums.ErpStockOutStatusEnum;
import com.ruoyi.erp.common.enums.InventoryOutStatusEnum;
import com.ruoyi.erp.common.enums.StockOutStatusEnum;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.erp.mapper.ErpStockOutDetailMapper;
import com.ruoyi.model.StockOutDetailModel;
import com.ruoyi.erp.service.IErpStockOutService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.shop.common.enums.RefundStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.domain.ShopOrderReturnApply;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.service.IShopOrderItemService;
import com.ruoyi.shop.service.IShopOrderReturnApplyService;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.system.domain.SysEmailDetailRecord;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysEmailDetailRecordService;
import com.ruoyi.system.service.ISysEmailRecordService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class TakeDeliveryTools {

   private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    @Autowired
    private IShopTakeDeliveryItemService shopTakeDeliveryItemService;

    @Autowired
    @Qualifier("shopOrderRefundApplyService")
    private IShopOrderReturnApplyService shopOrderRefundApplyService;
    @Autowired
    private IShopOrderService shopOrderService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private AsyncHandler asyncHandler;
    @Autowired
    private ISysEmailRecordService sysEmailRecordService;
    @Autowired
    private ISysEmailDetailRecordService sysEmailDetailRecordService;
    @Autowired
    private IErpWarehouseService erpWarehouseService;
    @Autowired
    @Qualifier("erpTakeSelfStockOutService")
    private  IErpStockOutService erpStockOutService;
    @Autowired
    private  ErpStockOutDetailMapper erpStockOutDetailMapper;
    @Autowired
    private IShopOrderItemService shopOrderItemService;


    public boolean isNeedResetRefundType(Long orderId) {
        boolean isNeedReset = true;
        List<ShopOrderReturnApply> returnApplyList = this.shopOrderRefundApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
                .eq(ShopOrderReturnApply::getOrderId, orderId));
        if (returnApplyList != null && returnApplyList.size() > 0) {
            for (ShopOrderReturnApply o : returnApplyList) {
                if (o.getStatus() != RefundStatusEnum.REVIEW_REJECT.getCode()) {
                    isNeedReset = false;
                    break;
                }
            }
        }
        return isNeedReset;
    }

//    /**
//     * 改为待核销
//     */
//    public void updateTakeDeliveryRecordWrittenOffStatus(Long orderId) {
//        this.updateTakeDeliveryRecordStatus(orderId, TakeDeliveryStatusEnums.CANCELLED.getCode(), TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
//    }

    /**
     * 改为已取消
     */
    public void updateTakeDeliveryRecordCancelStatus(Long orderId) {
//        this.updateTakeDeliveryRecordStatus(orderId, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode(), TakeDeliveryStatusEnums.CANCELLED.getCode());
        List<ErpTakeDeliveryRecord> takeDeliveryRecordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                .eq(ErpTakeDeliveryRecord::getOrderId, orderId)
                .eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode())
        );
        for (ErpTakeDeliveryRecord takeDeliveryRecord : takeDeliveryRecordList) {
            cancelTakeDelivery(takeDeliveryRecord);
        }
    }

    public void cancelTakeDelivery(ErpTakeDeliveryRecord takeDeliveryRecord){

        takeDeliveryRecord.setStatus(TakeDeliveryStatusEnums.CANCELLED.getCode());
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(takeDeliveryRecord.getOrderId());
        List<ErpTakeDeliveryItem> takeDeliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>().
                eq(ErpTakeDeliveryItem::getPickUpId, takeDeliveryRecord.getId()));
        List<ErpStockOut> stockOutList = erpStockOutService.getListByDeliveryOutBillNumber(takeDeliveryRecord.getId().toString(),null);
        List<StockOutDetailModel> stockOutDetailModelList;
        for (ErpStockOut erpStockOut : stockOutList) {
            if (erpStockOut.getStatus().equals(ErpStockOutStatusEnum.APPROVED.getCode())){
                stockOutDetailModelList=erpStockOutDetailMapper.getDetail(erpStockOut.getId());
                for (StockOutDetailModel stockOutDetailModel : stockOutDetailModelList) {
                    for (ErpTakeDeliveryItem erpTakeDeliveryItem : takeDeliveryItemList) {
                        if(stockOutDetailModel.getProductId().equals(erpTakeDeliveryItem.getProductId())&&
                            Objects.equals(stockOutDetailModel.getSkuStockId(), erpTakeDeliveryItem.getProductSkuId())){
                            erpTakeDeliveryItem.setOutQty(erpTakeDeliveryItem.getOutQty()-stockOutDetailModel.getOutQty());
                            break;
                        }
                    }
                }
                erpStockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
            } else if (erpStockOut.getStatus().equals(ErpStockOutStatusEnum.CREATED.getCode()) ){
                erpStockOut.setStatus(StockOutStatusEnum.CANCELLED.getCode());
            }
            erpStockOutService.updateById(erpStockOut);
        }
        ShopOrderItem shopOrderItem;
        List<ShopOrderItem> shopOrderItemUpdateList=new ArrayList<>();
        int cancelTakeQty;
        for (ErpTakeDeliveryItem erpTakeDeliveryItem : takeDeliveryItemList) {
            shopOrderItem= getShopOrderItem(shopOrderItemList,erpTakeDeliveryItem.getOrderItemId());
            if(shopOrderItem==null){
                throw new RuntimeException("对不起，系统错误！");
            }
            cancelTakeQty= (int) (erpTakeDeliveryItem.getTakeCount()-erpTakeDeliveryItem.getOutQty());
            if (cancelTakeQty!=0){
                shopOrderItem.setProductDeliveryQty(shopOrderItem.getProductDeliveryQty()-cancelTakeQty);
                shopOrderItemUpdateList.add(shopOrderItem);
            }
        }
        setShopTakeDeliveryOutStatus(takeDeliveryRecord,takeDeliveryItemList);
        shopTakeDeliveryItemService.updateBatchById(takeDeliveryItemList);
        shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);
        shopOrderItemService.updateBatchById(shopOrderItemUpdateList);
        sendEmailByCancel(takeDeliveryRecord);
    }

    public static ShopOrderItem getShopOrderItem(List<ShopOrderItem> shopOrderItemList,long itemID){
        ShopOrderItem resultItem=null;
        for (ShopOrderItem shopOrderItem : shopOrderItemList) {
            if (shopOrderItem.getId()==itemID){
                resultItem=shopOrderItem;
                break;
            }
        }
        return resultItem;
    }

    public void setShopTakeDeliveryOutStatus(ErpTakeDeliveryRecord deliveryRecord, List<ErpTakeDeliveryItem> takeDeliveryItemList) {
        int intOutStatus,intOut1Status,intOut2Status;
        intOutStatus=0; //未出仓
        intOut1Status=0;//已出仓
        intOut2Status=0;//出仓中
        for (ErpTakeDeliveryItem takeDeliveryItem : takeDeliveryItemList) {
            takeDeliveryItem.setStatus(TakeDeliveryStatusEnums.CANCELLED.getCode());
            if (takeDeliveryItem.getOutQty()==0){
                intOutStatus=1;
            } else if (takeDeliveryItem.getOutQty().equals(takeDeliveryItem.getTakeCount())) {
                intOut2Status=1;
            }else{
                intOut1Status=1;
            }
        }
        //出仓中
        if (intOut2Status==1&&intOut1Status==0&intOutStatus==0){
            deliveryRecord.setStockOutStatus(InventoryOutStatusEnum.OUT_OF_STOCK.getCode());
            //未出仓
        } else if (intOut2Status==0&&intOut1Status==0&intOutStatus==1) {
            deliveryRecord.setStockOutStatus(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode());
        }else{ //出仓中
            deliveryRecord.setStockOutStatus(InventoryOutStatusEnum.OUTING_OF_STOCK.getCode());
        }
    }

    //自提订单出仓发送邮件
    public void sendEmailByOut(ErpTakeDeliveryRecord deliveryRecord, ShopOrder order, String toMail) {
        //邮件主题模板
        String mailSubject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_STOCK_OUT);
        //邮件内容模板
        String mailContent = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_STOCK_OUT);
        this.sendEmail(deliveryRecord,order,toMail,mailSubject,mailContent);
    }

    //自提订单取消发送邮件
    public void sendEmailByCancel(ErpTakeDeliveryRecord deliveryRecord) {
        if(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode().equals(deliveryRecord.getStockOutStatus())){
            return;
        }
        ShopOrder order = shopOrderService.getById(deliveryRecord.getOrderId());
        ErpWarehouse warehouse = erpWarehouseService.getById(order.getWarehouseId());
        if(StringUtils.isEmpty(warehouse.getEmail())){
            return;
        }
        //邮件主题模板
        String mailSubject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_STOCK_CANCEL);
        //邮件内容模板
        String mailContent = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_STOCK_CANCEL);
        this.sendEmail(deliveryRecord,order,warehouse.getEmail(),mailSubject,mailContent);
    }


    public void sendEmail(ErpTakeDeliveryRecord deliveryRecord, ShopOrder order, String toMail, String mailSubject, String mailContent) {
        List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                .eq(ErpTakeDeliveryItem:: getPickUpId, deliveryRecord.getId()));
        StringBuilder buffer = new StringBuilder();
        for (ErpTakeDeliveryItem deliveryItem : deliveryItemList) {
            buffer.append(deliveryItem.getProductName());
            buffer.append(" ").append("x").append(deliveryItem.getTakeCount()).append("\n");
        }

        //填充邮件主题
        mailSubject = MessageFormat.format(mailSubject, DateFormatUtils.format(new Date(), "yyyyMMddHHmmss"));

        //填充邮件内容
        mailContent = MessageFormat.format(mailContent, deliveryRecord.getOrderSn(), deliveryRecord.getId(),
                order.getTakeArea(), deliveryRecord.getPickUpPoint(), deliveryRecord.getIdName(),
                deliveryRecord.getPickUpAreaCode() + deliveryRecord.getPickUpPhone(), buffer,DateFormatUtils.format(deliveryRecord.getExpectDeliveryTime(), "yyyy-MM-dd HH:mm:ss"));

        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);
        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setNumber(deliveryRecord.getId().toString());
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.REMINDER_OUT_OF_WAREHOUSE_EMAIL.getCode());
        emailRecord.setCreateTime(new Date());
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        String[] emails = toMail.split(",");
        for (String email : emails) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(email);
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }

        asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false);

    }

}
