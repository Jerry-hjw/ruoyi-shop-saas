package com.ruoyi.shop.tools;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.EmailDetailStatus;
import com.ruoyi.common.enums.EmailStatus;
import com.ruoyi.common.enums.EmailType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.model.OfflineSalesModel;
import com.ruoyi.shop.model.OfflineSalesProductModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.DateUtil;
import com.ruoyi.shop.utils.DocUtil;
import com.ruoyi.system.domain.SysEmailDetailRecord;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysEmailDetailRecordService;
import com.ruoyi.system.service.ISysEmailRecordService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.text.MessageFormat;
import java.util.*;

@Component
public class SendEmailTools {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private ISysEmailRecordService sysEmailRecordService;
    @Autowired
    private ISysEmailDetailRecordService sysEmailDetailRecordService;
    @Autowired
    private AsyncHandler asyncHandler;
    @Autowired
    private IShopDistributorService shopDistributorService;
    @Autowired
    private IShopMemberService shopMemberService;
    @Autowired
    private IShopFranchiseeService shopFranchiseeService;
    @Autowired
    private IShopOrderDeliveryService shopOrderDeliveryService;
    @Autowired
    private IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    @Autowired
    private IShopOrderItemService orderItemService;

    public void sendEmailByBankRemittance (ShopOrder shopOrder) {
        String subject;
        String content;

        if(PayTypeEnum.CHEQUE.getCode().equals(shopOrder.getPayType())){
            subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_CHEQUE);
            content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_CHEQUE);
        }else if(PayTypeEnum.CASH.getCode().equals(shopOrder.getPayType())){
            subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_CASH);
            content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_CASH);
        }else{
            subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_BANK_REMITTANCE);
            content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_BANK_REMITTANCE);
        }
        String toMail = "";
        if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.DOMESTIC.getCode())) {
            toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_BANK_REMITTANCE_EMAIL);
        } else if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_BANK_REMITTANCE_EMAIL);
        }
        this.sendEmail(shopOrder, subject, content, toMail);
    }

    public void sendEmail(ShopOrder shopOrder, String subject, String content, String toMail) {
        String mailSubject = MessageFormat.format(subject, WarehouseTypeEnum.convert(shopOrder.getWarehouseType()).getInfo(), shopOrder.getOrderSn());
        String mailContent = MessageFormat.format(content, shopOrder.getOrderSn(), DateFormatUtils.format(shopOrder.getCreateTime(), "yyyy-MM-dd HH:mm:ss")
                ,shopOrder.getMemberUsername(), shopOrder.getTotalAmount());

        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);
        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.REMINDER_OUT_OF_WAREHOUSE_EMAIL.getCode());
        emailRecord.setCreateTime(new Date());
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        String[] toSend = toMail.split(",");
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }
        this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false);
    }

    public void sendEmailByRefund(ShopOrderReturnApply shopOrderReturnApply) {
        String toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_RETURN_APPLICATION);
        this.sendEmailByRefund(shopOrderReturnApply,toMail);
    }

    //TODO 未完成
    public void sendEmailByRefund(ShopOrderReturnApply shopOrderReturnApply, String toMail) {
        String subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SUBJECT_OF_RETURN_REQUEST_EMAIL);
        String content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.RETURN_REQUEST_EMAIL_CONTENT);
        String mailSubject = MessageFormat.format(subject,shopOrderReturnApply.getOrderSn());
        String mailContent = MessageFormat.format(content,
                shopOrderReturnApply.getOrderSn(),
                DateFormatUtils.format(shopOrderReturnApply.getCreateTime(), "yyyy-MM-dd HH:mm:ss"),
                shopOrderReturnApply.getReturnName(),
                shopOrderReturnApply.getReturnPhone(),
                shopOrderReturnApply.getReturnAmount());

        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);
        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.ORDER_REFUND_REQUEST.getCode());
        emailRecord.setCreateTime(new Date());
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        String[] toSend = toMail.split(",");
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }
        this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false);
    }

    public void sendEmailByDistributorApply(ShopDistributor distributor) {
        String subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_DISTRIBUTOR_APPLICATION);
        String content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_DISTRIBUTOR_APPLICATION);
        this.sendEmail(distributor, subject, content);
    }

    private void sendEmail(ShopDistributor distributor, String subject, String content) {
        String toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DISTRIBUTOR_APPLICATION_EMAIL);
        String mailSubject = MessageFormat.format(subject, distributor.getId());
        String type = "";
        if (distributor.getDistributorType() != null) {
            if (distributor.getDistributorType() == 0) {
                type = "企业/组织";
            } else {
                type = "个人";
            }
        }
        String mailContent = MessageFormat.format(content, distributor.getId(), distributor.getName(), type, DateFormatUtils.format(distributor.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);
        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.NOTIFY_DISTRIBUTORS_TO_APPLY_FOR_EMAIL.getCode());
        emailRecord.setCreateTime(new Date());
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        String[] toSend = toMail.split(",");
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }
        this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false);
    }

    /**
     * 分销商提现申请邮件
     * @param withdrawRecord
     */
    public void sendEmailByDistributorWithdrawalApply(ShopWithdrawRecord withdrawRecord, ShopBankAccount shopBankAccount) {
        String subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_DISTRIBUTOR_WITHDRAWAL_APPLICATION);
        String content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_DISTRIBUTOR_WITHDRAWAL_APPLICATION);
        this.sendEmail(withdrawRecord, shopBankAccount, subject, content);
    }

    private void sendEmail(ShopWithdrawRecord withdrawRecord, ShopBankAccount shopBankAccount, String subject, String content) {
        String accountName;
        ShopFranchisee shopFranchisee = shopFranchiseeService.getById(withdrawRecord.getFranchiseeId());
        if (shopFranchisee != null) {
            accountName = shopFranchisee.getName();
        } else {
            ShopDistributor distributor = shopDistributorService.getById(withdrawRecord.getDistributorId());
            accountName = distributor.getName();
        }
        ShopMember member = shopMemberService.getById(withdrawRecord.getMemberId());
        String toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DISTRIBUTOR_WITHDRAW_EMAIL);
        String mailSubject = MessageFormat.format(subject, accountName);
        String mailContent = MessageFormat.format(content, member.getId(), member.getUsername(),member.getPhone(),accountName, withdrawRecord.getBankName(), withdrawRecord.getBankCard(), withdrawRecord.getWithdrawAmount(),
                DateFormatUtils.format(withdrawRecord.getWithdrawTime(), "yyyy-MM-dd HH:mm:ss"));
        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);
        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.DISTRIBUTOR_WITHDRAWAL_APPLICATION.getCode());
        emailRecord.setCreateTime(new Date());
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        String[] toSend = toMail.split(",");
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }
        this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false);
    }



    /**
     * 支付完成发货通知邮件
     * @param shopOrder
     */
    public void sendEmailPaymentCompletedDeliveryNotice(ShopOrder shopOrder) {
        String subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_PAYMENT_COMPLETED_DELIVERY_NOTICE);
        String content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_PAYMENT_COMPLETED_DELIVERY_NOTICE);
        logger.info("====send start===="+shopOrder.getOrderSn());
        this.sendEmail(shopOrder, subject, content);
    }

    /**
     * 支付完成发邮件
     * 订单号、支付完成时间、发货单号、收件人、收件地址、商品+数量、备注
     */
    private void sendEmail(ShopOrder shopOrder, String subject, String content) {
        logger.info("=====sendEmail=====");
        Long shopOrderDeliveryId = shopOrderDeliveryService.getByOrderIdForInt(shopOrder.getId());

        String address = shopOrder.getReceiverProvince() + " " + shopOrder.getReceiverCity() + " " + shopOrder.getReceiverRegion() + " " + shopOrder.getReceiverDetailAddress();

        List<ShopOrderDeliveryItemSendMailDomain> itemList = shopOrderDeliveryItemService.getOrderItemByOrderId(shopOrder.getId());
        String productName = "";
        logger.info("=====shopOrderDeliveryId====="+shopOrderDeliveryId);
        logger.info("=====address====="+address);
        logger.info("=====itemList.size====="+itemList.size());
        for (ShopOrderDeliveryItemSendMailDomain item : itemList) {
            String unionName = "";
            if (item.getUnionName() != null && !item.getUnionName().isEmpty()) {
                unionName = item.getUnionName();
            }

            productName += item.getProductName() + " * " + item.getProductQuantity() + " " + unionName + "<br>";

        }
        String remark = "";
        if (StringUtils.isNotBlank(shopOrder.getNote())) {
            remark = shopOrder.getNote();
        }
        logger.info("=====productName====="+productName);
        String toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.PAYMENT_COMPLETED_DELIVERY_NOTICE_EMAIL);
        logger.info("=====toMail====="+toMail);
        String mailSubject = MessageFormat.format(subject, shopOrder.getOrderSn());
        logger.info("=====mailSubject====="+mailSubject);
        String mailContent = MessageFormat.format(content,
                shopOrder.getOrderSn(),
                DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"),
                shopOrderDeliveryId,
                shopOrder.getReceiverName(),
                shopOrder.getReceiverPhone(),
                address,
                productName,
                remark);
        logger.info("=====mailContent====="+mailContent);
        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);

        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.PAYMENT_COMPLETED_DELIVERY_NOTICE.getCode());
        emailRecord.setCreateTime(new Date());
        logger.info("=====sysEmailRecordService.save(emailRecord)=====");
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        logger.info("=====toMail====="+toMail);
        String[] toSend = toMail.split(",");
        logger.info("=====toSend.length====="+toSend.length);
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            logger.info("=====this.sysEmailDetailRecordService.save(emailDetailRecord)=====");
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }

        // 处理附件
        try {
            logger.info("=====处理附件 start=====");
            Map<String, Object> formDataMap = this.getFormData(shopOrder, shopOrderDeliveryId);
            // 读取发货单
            String shippingFormFilePath = Objects.requireNonNull(SendEmailTools.class.getResource("/")).getPath() + "templates/shipping_form.docx";
            shippingFormFilePath= java.net.URLDecoder.decode(shippingFormFilePath,"utf-8");
            logger.info("=====shippingFormFilePath====="+shippingFormFilePath);
            File shippingFormFile = ResourceUtils.getFile(shippingFormFilePath);
            Configure config = Configure.builder().bind("products", new LoopRowTableRenderPolicy()).build();

            XWPFTemplate template = XWPFTemplate.compile(shippingFormFile, config);
            template.render(formDataMap);

            String renderedDocFilePath = DocUtil.getAbsoluteFile(DocUtil.encodingFilename("shippingForm"));
            String renderedPdfFilePath = DocUtil.getAbsoluteFile(DocUtil.encodingFilenamePdf("shippingForm"));
            template.write(new FileOutputStream(renderedDocFilePath));
            DocUtil.doc2pdf(renderedDocFilePath, renderedPdfFilePath);

            Map<String, File> attachmentFileMap = new HashMap<>();
            attachmentFileMap.put("发货单", new File(renderedPdfFilePath));
            logger.info("=====处理附件完成后执行发送邮件 send email start=====");
            this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false, attachmentFileMap);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            logger.info("=====shopOrder.getOrderSn()====="+shopOrder.getOrderSn());
            logger.info("=====e.getMessage====="+e.getMessage());
            logger.info("=====邮件发送失败====");
            throw new RuntimeException("邮件发送失败");
        }

    }

    public void sendFinanceEmail(Map<String, Object> map) {

        String subject = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_SUBJECT_OF_PURCHASEPAYMENT_FINANCE);
        String content = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_CONTENT_OF_PURCHASEPAYMENT_FINANCE);
        logger.info("====send start===="+map);
        this.sendEmail(map,subject,content);
    }

    private void sendEmail(Map<String, Object> map, String subject, String content) {

        String toMail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_FINANCE_APPLICATION);
        logger.info("=====toMail====="+toMail);
        String mailSubject = MessageFormat.format(subject, map.get("purchaseOrderId"));
        logger.info("=====mailSubject====="+mailSubject);
        String mailContent = MessageFormat.format(content,
                map.get("purchaseOrderId"),
                map.get("paymentPlanId"),
                map.get("totalAmount"),
                map.get("payAmount"),
                map.get("planPayDate")
                );

        logger.info("=====mailContent====="+mailContent);
        //邮件重发次数
        String trySendCount = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.MAIL_RESENDS_TIMES);

        SysEmailRecord emailRecord = new SysEmailRecord();
        emailRecord.setSubject(mailSubject);
        emailRecord.setContent(mailContent);
        emailRecord.setStatus(EmailStatus.FAIL.getCode());
        emailRecord.setType(EmailType.PAYMENT_COMPLETED_DELIVERY_NOTICE.getCode());
        emailRecord.setCreateTime(new Date());
        logger.info("=====sysEmailRecordService.save(emailRecord)=====");
        sysEmailRecordService.save(emailRecord);

        List<SysEmailDetailRecord> emailDetailRecords = new ArrayList<>();
        logger.info("=====toMail====="+toMail);
        String[] toSend = toMail.split(",");
        logger.info("=====toSend.length====="+toSend.length);
        for (String s : toSend) {
            SysEmailDetailRecord emailDetailRecord = new SysEmailDetailRecord();
            emailDetailRecord.setEmailRecordId(emailRecord.getId());
            emailDetailRecord.setStatus(EmailDetailStatus.FAIL.getCode());
            emailDetailRecord.setCreateTime(new Date());
            emailDetailRecord.setSendNumber(0);
            emailDetailRecord.setToEmail(s);
            logger.info("=====this.sysEmailDetailRecordService.save(emailDetailRecord)=====");
            this.sysEmailDetailRecordService.save(emailDetailRecord);
            emailDetailRecords.add(emailDetailRecord);
        }

        // 处理附件
        try {

            this.asyncHandler.send(emailRecord, emailDetailRecords, Integer.parseInt(trySendCount), false, null);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            logger.info("=====e.getMessage====="+e.getMessage());
            logger.info("=====邮件发送失败====");
            throw new RuntimeException("邮件发送失败");
        }

    }

    public Map<String, Object> getFormData(ShopOrder shopOrder, Long shopOrderDeliveryId) {
        Map<String, Object> data = new HashMap<>(2);
        OfflineSalesModel record = new OfflineSalesModel();
        record.setOrderSn(shopOrder.getOrderSn());
        record.setCreateTime(DateUtil.formatDate(shopOrder.getCreateTime()));
        if (shopOrder.getMemberId() != null) {
            ShopMember shopMember = this.shopMemberService.getById(shopOrder.getMemberId());
            record.setMemberName(StringUtils.isNotEmpty(shopMember.getRealName()) ? shopMember.getRealName() : shopOrder.getMemberUsername());
        } else {
            record.setMemberName(shopOrder.getMemberUsername());
        }
        String payType = "";
        if (shopOrder.getPayType() != null) {
            payType = Objects.requireNonNull(PayTypeEnum.convert(shopOrder.getPayType())).getName();
            if (IsPayAtTheStoreEnum.Y.getCode().equals(shopOrder.getIsPayAtTheStore())) {
                payType += "(到店)";
            }
        }
        record.setPayType(payType);
        record.setReceiveAddress(shopOrder.getReceiverProvince() + " " + shopOrder.getReceiverCity() + " " + shopOrder.getReceiverRegion() + " " + shopOrder.getReceiverDetailAddress());
        record.setReceiverName(shopOrder.getReceiverName());
        record.setReceiverPhone(shopOrder.getReceiverPhone());
        record.setRemark(shopOrder.getNote());
        record.setDeliveryId(shopOrderDeliveryId);
        data.put("order", record);

        List<ShopOrderItem> shopOrderItemList = this.orderItemService.getOrderItemListByOrderId(shopOrder.getId());
        List<OfflineSalesProductModel> products = new ArrayList<>();
        OfflineSalesProductModel product;
        int i = 1;
        for (ShopOrderItem item : shopOrderItemList) {
            product = new OfflineSalesProductModel();
            product.setProductName(item.getProductName());
            product.setProductSn(item.getProductSn());
            product.setProductQuantity(item.getProductQuantity());
            product.setSerialNumber(i++);
            products.add(product);
        }
        data.put("products", products);
        return data;
    }

    public static void main(String[] args) throws FileNotFoundException {
        String filePath = Objects.requireNonNull(SendEmailTools.class.getResource("/")).getPath() + "templates/shipping_form.docx";
        File file = ResourceUtils.getFile(filePath);
        System.out.println("~");
    }

}
