package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

public class OrderRequest implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 5451300601464120895L;

	/**
	 * 订单编号
	 */
	@JSONField(ordinal = 1)
	private String orderNo;
	
	/**
	 * 商品金额
	 */
	@JSONField(ordinal = 2)
	private String goodsValue;
	
	/**
	 * 运费
	 */
	@JSONField(ordinal = 3)
	private String freight;
	
	/**
	 * 保费
	 */
	@JSONField(ordinal = 4)
	private String insuredFee;
	
	/**
	 * 非现金抵扣金额, 使用积分、虚拟货币、代金券等非现金支付金额，无则填写"0"
	 */
	@JSONField(ordinal = 5)
	private String discount;
	
	/**
	 * 代扣税款
	 */
	@JSONField(ordinal = 6)
	private String taxTotal;
	
	/**
	 * 实际支付金
	 */
	@JSONField(ordinal = 7)
	private String acturalPaid;
	
	/**
	 * 订购人注册号
	 */
	@JSONField(ordinal = 8)
	private String buyerRegNo;
	
	/**
	 * 订购人姓名
	 */
	@JSONField(ordinal = 9)
	private String buyerName;
	
	/**
	 * 订购人电话
	 */
	@JSONField(ordinal = 10)
	private String buyerTelephone;
	
	/**
	 * 订购人证件类型
	 */
	@JSONField(ordinal = 11)
	private String buyerIdType;
	
	/**
	 * 订购人证件号
	 */
	@JSONField(ordinal = 12)
	private String buyerIdNumber;
	
	/**
	 * 支付企业代
	 */
	@JSONField(ordinal = 13)
	private String payCode;
	
	/**
	 * 支付企业名
	 */
	@JSONField(ordinal = 14)
	private String payName;
	
	/**
	 * 支付交易编号
	 */
	@JSONField(ordinal = 15)
	private String payTransactionId;
	
	/**
	 * 收货人姓名
	 */
	@JSONField(ordinal = 16)
	private String consignee;
	
	/**
	 * 收货人电话
	 */
	@JSONField(ordinal = 17)
	private String consigneeTelephone;
	
	/**
	 * 收货地址
	 */
	@JSONField(ordinal = 18)
	private String consigneeAddress;
	
	/**
	 * 省
	 */
	@JSONField(ordinal = 19)
	private String consigneeProvince;
	
	/**
	 * 市
	 */
	@JSONField(ordinal = 20)
	private String consigneeCity;
	
	/**
	 * 区
	 */
	@JSONField(ordinal = 21)
	private String consigneeArea;
	
	/**
	 * 贸易方式 1210, 9610
	 */
	@JSONField(ordinal = 22)
	private String tradeMode;
	
	/**
	 * 物料List对象
	 */
	@JSONField(name = "items", ordinal = 23)
	private List<ItemRequest> items;

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getGoodsValue() {
		return goodsValue;
	}

	public void setGoodsValue(String goodsValue) {
		this.goodsValue = goodsValue;
	}

	public String getFreight() {
		return freight;
	}

	public void setFreight(String freight) {
		this.freight = freight;
	}

	public String getInsuredFee() {
		return insuredFee;
	}

	public void setInsuredFee(String insuredFee) {
		this.insuredFee = insuredFee;
	}

	public String getDiscount() {
		return discount;
	}

	public void setDiscount(String discount) {
		this.discount = discount;
	}

	public String getTaxTotal() {
		return taxTotal;
	}

	public void setTaxTotal(String taxTotal) {
		this.taxTotal = taxTotal;
	}

	public String getActuralPaid() {
		return acturalPaid;
	}

	public void setActuralPaid(String acturalPaid) {
		this.acturalPaid = acturalPaid;
	}

	public String getBuyerRegNo() {
		return buyerRegNo;
	}

	public void setBuyerRegNo(String buyerRegNo) {
		this.buyerRegNo = buyerRegNo;
	}

	public String getBuyerName() {
		return buyerName;
	}

	public void setBuyerName(String buyerName) {
		this.buyerName = buyerName;
	}

	public String getBuyerTelephone() {
		return buyerTelephone;
	}

	public void setBuyerTelephone(String buyerTelephone) {
		this.buyerTelephone = buyerTelephone;
	}

	public String getBuyerIdType() {
		return buyerIdType;
	}

	public void setBuyerIdType(String buyerIdType) {
		this.buyerIdType = buyerIdType;
	}

	public String getBuyerIdNumber() {
		return buyerIdNumber;
	}

	public void setBuyerIdNumber(String buyerIdNumber) {
		this.buyerIdNumber = buyerIdNumber;
	}

	public String getPayCode() {
		return payCode;
	}

	public void setPayCode(String payCode) {
		this.payCode = payCode;
	}

	public String getPayName() {
		return payName;
	}

	public void setPayName(String payName) {
		this.payName = payName;
	}

	public String getPayTransactionId() {
		return payTransactionId;
	}

	public void setPayTransactionId(String payTransactionId) {
		this.payTransactionId = payTransactionId;
	}

	public String getConsignee() {
		return consignee;
	}

	public void setConsignee(String consignee) {
		this.consignee = consignee;
	}

	public String getConsigneeTelephone() {
		return consigneeTelephone;
	}

	public void setConsigneeTelephone(String consigneeTelephone) {
		this.consigneeTelephone = consigneeTelephone;
	}

	public String getConsigneeAddress() {
		return consigneeAddress;
	}

	public void setConsigneeAddress(String consigneeAddress) {
		this.consigneeAddress = consigneeAddress;
	}

	public String getConsigneeProvince() {
		return consigneeProvince;
	}

	public void setConsigneeProvince(String consigneeProvince) {
		this.consigneeProvince = consigneeProvince;
	}

	public String getConsigneeCity() {
		return consigneeCity;
	}

	public void setConsigneeCity(String consigneeCity) {
		this.consigneeCity = consigneeCity;
	}

	public String getConsigneeArea() {
		return consigneeArea;
	}

	public void setConsigneeArea(String consigneeArea) {
		this.consigneeArea = consigneeArea;
	}

	public List<ItemRequest> getItems() {
		return items;
	}

	public void setItems(List<ItemRequest> items) {
		this.items = items;
	}

	public String getTradeMode() {
		return tradeMode;
	}

	public void setTradeMode(String tradeMode) {
		this.tradeMode = tradeMode;
	}
	
}
