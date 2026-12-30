package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单对象 shop_order
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
public class ShopOrderModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "提交时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "用户帐号")
    private String memberUsername;

    @Excel(name = "收货人")
    private String receiverName;

    @Excel(name = "收货人手机号")
    private String receiverPhone;

    @Excel(name = "订单金额")
    private BigDecimal totalAmount;

    @Excel(name = "支付方式", readConverterExp = "0=未支付,1=支付宝,2=微信")
    private Integer payType;

    @Excel(name = "订单来源", readConverterExp = "0=订单,1=app订单")
    private Integer sourceType;

    @Excel(name = "是否售后处理中", readConverterExp = "0=否,1=是")
    private Integer isAfterSaleServiceProcessing;

    @Excel(name = "订单状态", readConverterExp = "0=待付款,1=待发货,2=已发货,3=已完成,4=已关闭,5=无效订单")
    private Integer status;

    @Excel(name = "仓库类型", readConverterExp = "0=保税仓,1=国内仓,2=海外仓")
    private Integer warehouseType;

    @Excel(name = "具体仓库")
    private String warehouseName;

    private String promoterId;


    private String promoterName;

    private Long id;

    private Long memberId;

    private Long couponId;

    private BigDecimal payAmount;

    private BigDecimal freightAmount;

    private BigDecimal promotionAmount;

    private BigDecimal integrationAmount;

    private BigDecimal couponAmount;

    private BigDecimal discountAmount;

    private Integer orderType;

    private String deliveryCompany;

    private String deliverySn;

    private Long autoConfirmDay;

    private Long integration;

    private Long growth;

    private String promotionInfo;

    private Integer billType;

    private String billHeader;

    private String billContent;

    private String billReceiverPhone;

    private String billReceiverEmail;

    private String receiverPostCode;

    private String receiverProvince;

    private String receiverCity;

    private String receiverRegion;

    private String receiverDetailAddress;

    private String note;

    private Integer confirmStatus;

    private Integer deleteStatus;

    private Long useIntegration;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date commentTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyTime;

    private String waybillNumber;

    private String isPartDelivery;

    private String receiptVoucher;

    private BigDecimal actualReceivedAmount;

    private String channelOrderNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date billTime;

    private List<ShopOrderDelivery> shopOrderDeliveryList;

    private BigDecimal billTaxRate;

    private BigDecimal billAmount;

    private String billRemark;

    private Integer billStatus;

    private Long distributorId;

    private Long secDistributorId;

    private Integer settlementStatus;

    private BigDecimal tax;

    private BigDecimal tariff;

    private BigDecimal valueAddedTax;

    private BigDecimal exciseTax;

    private BigDecimal unitCost;

    private String areaCode;

    private Integer refundType;

    private String initalRequest;

    private String initalResponse;

    private Boolean isPlaceOrder;

    private String payUrl;

    private String applyToCustomsId;

    private Integer applyToCustomsState;

    private String applyToCustomsResponseMessage;

    private BigDecimal channelTransAmount;

    private String outOrderId;

    private String refundMerReferenceId;

    private Integer isReturnFreight;

    private Date returnFreightTime;

    private String subOrderId;

    private String merReferenceId;

    private String userName;

    private String idCardNo;

    private BigDecimal distributorProfit;

    private Integer commentStatus;

    private String takeArea;

    private String billEnterpriseAddress;

    private String billEnterpriseTelephone;

    private String billDepositBank;

    private String billDepositAccount;

    private String billTax;

    private String billHeaderType;

    private String billHeaderContent;

    private String remittanceOrderNo;

    private String remittanceBankAccount;

    private BigDecimal remittanceAmount;

    private String remittanceCertificate;

    // --------------------------------------------------

    private String memberPhone;

    private Date beginTime;

    private Date endTime;

    private Integer isBankCertificateUploaded;

    private Integer isPushWarehouse;

    private Long productCount;

    /**
     * POS机id
     */
    private Long posId;

    /**
     * 操作员id
     */
    private Long operatorId;

    /**
     * mop支付金额
     */
    private BigDecimal mopPrice;

    /**
     * hkd支付金额
     */
    private BigDecimal hkdPrice;

    private Integer[] statuss;

    private Integer[] sourceTypes;

    private String orderBy;

    private Date beginPayTime;

    private Date endPayTime;

    private String keyword;

    /**
     * 是否为到店支付
     */
    private Integer isPayAtTheStore;

    private Integer querySource;

    private BigDecimal memberDiscountAmount;

    /**
     * 是否日结
     */
    private Integer isDailySettlement;

    /**
     * 加盟商ID
     */
    private Long franchiseeId;

    private Date settleTimeBegin;

    private Date settleTimeEnd;

    private String distributorName;

    private String secDistributorName;

    private Long salesPointId;

    private String salesPointName;

    private Long warehouseSubId;

    //    具体子仓库
    private String warehouseSubName;

    //首页跳转筛选
    private Integer skipType;

    private BigDecimal chargeAmount;

    private BigDecimal ShippingCouponAmount;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getCouponId() {
        return couponId;
    }

    public void setCouponId(Long couponId) {
        this.couponId = couponId;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getMemberUsername() {
        return memberUsername;
    }

    public void setMemberUsername(String memberUsername) {
        this.memberUsername = memberUsername;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public BigDecimal getPromotionAmount() {
        return promotionAmount;
    }

    public void setPromotionAmount(BigDecimal promotionAmount) {
        this.promotionAmount = promotionAmount;
    }

    public BigDecimal getIntegrationAmount() {
        return integrationAmount;
    }

    public void setIntegrationAmount(BigDecimal integrationAmount) {
        this.integrationAmount = integrationAmount;
    }

    public BigDecimal getCouponAmount() {
        return couponAmount;
    }

    public void setCouponAmount(BigDecimal couponAmount) {
        this.couponAmount = couponAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getSourceType() {
        return sourceType;
    }

    public void setSourceType(Integer sourceType) {
        this.sourceType = sourceType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public String getDeliveryCompany() {
        return deliveryCompany;
    }

    public void setDeliveryCompany(String deliveryCompany) {
        this.deliveryCompany = deliveryCompany;
    }

    public String getDeliverySn() {
        return deliverySn;
    }

    public void setDeliverySn(String deliverySn) {
        this.deliverySn = deliverySn;
    }

    public Long getAutoConfirmDay() {
        return autoConfirmDay;
    }

    public void setAutoConfirmDay(Long autoConfirmDay) {
        this.autoConfirmDay = autoConfirmDay;
    }

    public Long getIntegration() {
        return integration;
    }

    public void setIntegration(Long integration) {
        this.integration = integration;
    }

    public Long getGrowth() {
        return growth;
    }

    public void setGrowth(Long growth) {
        this.growth = growth;
    }

    public String getPromotionInfo() {
        return promotionInfo;
    }

    public void setPromotionInfo(String promotionInfo) {
        this.promotionInfo = promotionInfo;
    }

    public Integer getBillType() {
        return billType;
    }

    public void setBillType(Integer billType) {
        this.billType = billType;
    }

    public String getBillHeader() {
        return billHeader;
    }

    public void setBillHeader(String billHeader) {
        this.billHeader = billHeader;
    }

    public String getBillContent() {
        return billContent;
    }

    public void setBillContent(String billContent) {
        this.billContent = billContent;
    }

    public String getBillReceiverPhone() {
        return billReceiverPhone;
    }

    public void setBillReceiverPhone(String billReceiverPhone) {
        this.billReceiverPhone = billReceiverPhone;
    }

    public String getBillReceiverEmail() {
        return billReceiverEmail;
    }

    public void setBillReceiverEmail(String billReceiverEmail) {
        this.billReceiverEmail = billReceiverEmail;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverPostCode() {
        return receiverPostCode;
    }

    public void setReceiverPostCode(String receiverPostCode) {
        this.receiverPostCode = receiverPostCode;
    }

    public String getReceiverProvince() {
        return receiverProvince;
    }

    public void setReceiverProvince(String receiverProvince) {
        this.receiverProvince = receiverProvince;
    }

    public String getReceiverCity() {
        return receiverCity;
    }

    public void setReceiverCity(String receiverCity) {
        this.receiverCity = receiverCity;
    }

    public String getReceiverRegion() {
        return receiverRegion;
    }

    public void setReceiverRegion(String receiverRegion) {
        this.receiverRegion = receiverRegion;
    }

    public String getReceiverDetailAddress() {
        return receiverDetailAddress;
    }

    public void setReceiverDetailAddress(String receiverDetailAddress) {
        this.receiverDetailAddress = receiverDetailAddress;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getConfirmStatus() {
        return confirmStatus;
    }

    public void setConfirmStatus(Integer confirmStatus) {
        this.confirmStatus = confirmStatus;
    }

    public Integer getDeleteStatus() {
        return deleteStatus;
    }

    public void setDeleteStatus(Integer deleteStatus) {
        this.deleteStatus = deleteStatus;
    }

    public Long getUseIntegration() {
        return useIntegration;
    }

    public void setUseIntegration(Long useIntegration) {
        this.useIntegration = useIntegration;
    }

    public Date getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(Date paymentTime) {
        this.paymentTime = paymentTime;
    }

    public Date getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(Date deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public Date getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Date receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Date getCommentTime() {
        return commentTime;
    }

    public void setCommentTime(Date commentTime) {
        this.commentTime = commentTime;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public String getWaybillNumber() {
        return waybillNumber;
    }

    public void setWaybillNumber(String waybillNumber) {
        this.waybillNumber = waybillNumber;
    }

    public String getIsPartDelivery() {
        return isPartDelivery;
    }

    public void setIsPartDelivery(String isPartDelivery) {
        this.isPartDelivery = isPartDelivery;
    }

    public String getReceiptVoucher() {
        return receiptVoucher;
    }

    public void setReceiptVoucher(String receiptVoucher) {
        this.receiptVoucher = receiptVoucher;
    }

    public BigDecimal getActualReceivedAmount() {
        return actualReceivedAmount;
    }

    public void setActualReceivedAmount(BigDecimal actualReceivedAmount) {
        this.actualReceivedAmount = actualReceivedAmount;
    }

    public String getChannelOrderNo() {
        return channelOrderNo;
    }

    public void setChannelOrderNo(String channelOrderNo) {
        this.channelOrderNo = channelOrderNo;
    }

    public Date getBillTime() {
        return billTime;
    }

    public void setBillTime(Date billTime) {
        this.billTime = billTime;
    }

    public List<ShopOrderDelivery> getShopOrderDeliveryList() {
        return shopOrderDeliveryList;
    }

    public void setShopOrderDeliveryList(List<ShopOrderDelivery> shopOrderDeliveryList) {
        this.shopOrderDeliveryList = shopOrderDeliveryList;
    }

    public BigDecimal getBillTaxRate() {
        return billTaxRate;
    }

    public void setBillTaxRate(BigDecimal billTaxRate) {
        this.billTaxRate = billTaxRate;
    }

    public BigDecimal getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(BigDecimal billAmount) {
        this.billAmount = billAmount;
    }

    public String getBillRemark() {
        return billRemark;
    }

    public void setBillRemark(String billRemark) {
        this.billRemark = billRemark;
    }

    public Integer getBillStatus() {
        return billStatus;
    }

    public void setBillStatus(Integer billStatus) {
        this.billStatus = billStatus;
    }

    public Long getDistributorId() {
        return distributorId;
    }

    public void setDistributorId(Long distributorId) {
        this.distributorId = distributorId;
    }

    public Integer getSettlementStatus() {
        return settlementStatus;
    }

    public void setSettlementStatus(Integer settlementStatus) {
        this.settlementStatus = settlementStatus;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public BigDecimal getTariff() {
        return tariff;
    }

    public void setTariff(BigDecimal tariff) {
        this.tariff = tariff;
    }

    public BigDecimal getValueAddedTax() {
        return valueAddedTax;
    }

    public void setValueAddedTax(BigDecimal valueAddedTax) {
        this.valueAddedTax = valueAddedTax;
    }

    public BigDecimal getExciseTax() {
        return exciseTax;
    }

    public void setExciseTax(BigDecimal exciseTax) {
        this.exciseTax = exciseTax;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    public Integer getRefundType() {
        return refundType;
    }

    public void setRefundType(Integer refundType) {
        this.refundType = refundType;
    }

    public String getInitalRequest() {
        return initalRequest;
    }

    public void setInitalRequest(String initalRequest) {
        this.initalRequest = initalRequest;
    }

    public String getInitalResponse() {
        return initalResponse;
    }

    public void setInitalResponse(String initalResponse) {
        this.initalResponse = initalResponse;
    }

    public Boolean getPlaceOrder() {
        return isPlaceOrder;
    }

    public void setPlaceOrder(Boolean placeOrder) {
        isPlaceOrder = placeOrder;
    }

    public String getPayUrl() {
        return payUrl;
    }

    public void setPayUrl(String payUrl) {
        this.payUrl = payUrl;
    }

    public String getApplyToCustomsId() {
        return applyToCustomsId;
    }

    public void setApplyToCustomsId(String applyToCustomsId) {
        this.applyToCustomsId = applyToCustomsId;
    }

    public Long getSecDistributorId() {
        return secDistributorId;
    }

    public void setSecDistributorId(Long secDistributorId) {
        this.secDistributorId = secDistributorId;
    }

    public Integer getApplyToCustomsState() {
        return applyToCustomsState;
    }

    public void setApplyToCustomsState(Integer applyToCustomsState) {
        this.applyToCustomsState = applyToCustomsState;
    }

    public String getApplyToCustomsResponseMessage() {
        return applyToCustomsResponseMessage;
    }

    public void setApplyToCustomsResponseMessage(String applyToCustomsResponseMessage) {
        this.applyToCustomsResponseMessage = applyToCustomsResponseMessage;
    }

    public BigDecimal getChannelTransAmount() {
        return channelTransAmount;
    }

    public void setChannelTransAmount(BigDecimal channelTransAmount) {
        this.channelTransAmount = channelTransAmount;
    }

    public String getOutOrderId() {
        return outOrderId;
    }

    public void setOutOrderId(String outOrderId) {
        this.outOrderId = outOrderId;
    }

    public String getRefundMerReferenceId() {
        return refundMerReferenceId;
    }

    public void setRefundMerReferenceId(String refundMerReferenceId) {
        this.refundMerReferenceId = refundMerReferenceId;
    }

    public Integer getIsReturnFreight() {
        return isReturnFreight;
    }

    public void setIsReturnFreight(Integer isReturnFreight) {
        this.isReturnFreight = isReturnFreight;
    }

    public Date getReturnFreightTime() {
        return returnFreightTime;
    }

    public void setReturnFreightTime(Date returnFreightTime) {
        this.returnFreightTime = returnFreightTime;
    }

    public String getSubOrderId() {
        return subOrderId;
    }

    public void setSubOrderId(String subOrderId) {
        this.subOrderId = subOrderId;
    }

    public String getMerReferenceId() {
        return merReferenceId;
    }

    public void setMerReferenceId(String merReferenceId) {
        this.merReferenceId = merReferenceId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getIdCardNo() {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    public BigDecimal getDistributorProfit() {
        return distributorProfit;
    }

    public void setDistributorProfit(BigDecimal distributorProfit) {
        this.distributorProfit = distributorProfit;
    }

    public Integer getCommentStatus() {
        return commentStatus;
    }

    public void setCommentStatus(Integer commentStatus) {
        this.commentStatus = commentStatus;
    }

    public String getTakeArea() {
        return takeArea;
    }

    public void setTakeArea(String takeArea) {
        this.takeArea = takeArea;
    }

    public String getBillEnterpriseAddress() {
        return billEnterpriseAddress;
    }

    public void setBillEnterpriseAddress(String billEnterpriseAddress) {
        this.billEnterpriseAddress = billEnterpriseAddress;
    }

    public String getBillEnterpriseTelephone() {
        return billEnterpriseTelephone;
    }

    public void setBillEnterpriseTelephone(String billEnterpriseTelephone) {
        this.billEnterpriseTelephone = billEnterpriseTelephone;
    }

    public String getBillDepositBank() {
        return billDepositBank;
    }

    public void setBillDepositBank(String billDepositBank) {
        this.billDepositBank = billDepositBank;
    }

    public String getBillDepositAccount() {
        return billDepositAccount;
    }

    public void setBillDepositAccount(String billDepositAccount) {
        this.billDepositAccount = billDepositAccount;
    }

    public String getBillTax() {
        return billTax;
    }

    public void setBillTax(String billTax) {
        this.billTax = billTax;
    }

    public String getBillHeaderType() {
        return billHeaderType;
    }

    public void setBillHeaderType(String billHeaderType) {
        this.billHeaderType = billHeaderType;
    }

    public String getBillHeaderContent() {
        return billHeaderContent;
    }

    public void setBillHeaderContent(String billHeaderContent) {
        this.billHeaderContent = billHeaderContent;
    }

    public String getRemittanceOrderNo() {
        return remittanceOrderNo;
    }

    public void setRemittanceOrderNo(String remittanceOrderNo) {
        this.remittanceOrderNo = remittanceOrderNo;
    }

    public String getRemittanceBankAccount() {
        return remittanceBankAccount;
    }

    public void setRemittanceBankAccount(String remittanceBankAccount) {
        this.remittanceBankAccount = remittanceBankAccount;
    }

    public BigDecimal getRemittanceAmount() {
        return remittanceAmount;
    }

    public void setRemittanceAmount(BigDecimal remittanceAmount) {
        this.remittanceAmount = remittanceAmount;
    }

    public String getRemittanceCertificate() {
        return remittanceCertificate;
    }

    public void setRemittanceCertificate(String remittanceCertificate) {
        this.remittanceCertificate = remittanceCertificate;
    }

    public Integer getIsAfterSaleServiceProcessing() {
        return isAfterSaleServiceProcessing;
    }

    public void setIsAfterSaleServiceProcessing(Integer isAfterSaleServiceProcessing) {
        this.isAfterSaleServiceProcessing = isAfterSaleServiceProcessing;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public void setMemberPhone(String memberPhone) {
        this.memberPhone = memberPhone;
    }

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getIsBankCertificateUploaded() {
        return isBankCertificateUploaded;
    }

    public void setIsBankCertificateUploaded(Integer isBankCertificateUploaded) {
        this.isBankCertificateUploaded = isBankCertificateUploaded;
    }

    public ShopOrderModel() {
    }

    public ShopOrderModel(String orderSn, Long posId, Long operatorId) {
        this.orderSn = orderSn;
        this.posId = posId;
        this.operatorId = operatorId;
    }

    public ShopOrderModel(String orderSn, Long posId) {
        this.orderSn = orderSn;
        this.posId = posId;
    }

    public Integer getIsPushWarehouse() {
        return isPushWarehouse;
    }

    public void setIsPushWarehouse(Integer isPushWarehouse) {
        this.isPushWarehouse = isPushWarehouse;
    }

    public Integer getQuerySource() {
        return querySource;
    }

    public void setQuerySource(Integer querySource) {
        this.querySource = querySource;
    }

    public String getPromoterId() {
        return promoterId;
    }

    public void setPromoterId(String promoterId) {
        this.promoterId = promoterId;
    }

    public Integer getSkipType() {
        return skipType;
    }

    public void setSkipType(Integer skipType) {
        this.skipType = skipType;
    }

    public BigDecimal getChargeAmount() {
        return chargeAmount;
    }

    public void setChargeAmount(BigDecimal chargeAmount) {
        this.chargeAmount = chargeAmount;
    }
}
