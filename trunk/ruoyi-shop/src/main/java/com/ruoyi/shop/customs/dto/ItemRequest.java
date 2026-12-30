package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class ItemRequest implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5399775083521443463L;

	/**
	 * 订单编号
	 */
	@JSONField(ordinal = 1)
	private String orderNo;
	
	/**
	 * 商品序号
	 */
	@JSONField(ordinal = 2)
	private String gnum;
	
	/**
	 * 商品货号
	 */
	@JSONField(ordinal = 3)
	private String itemNo;
	
	/**
	 * 数量
	 */
	@JSONField(ordinal = 4)
	private String qty;
	
	/**
	 * 单价
	 */
	@JSONField(ordinal = 5)
	private String price;
	
	/**
	 * 总价
	 */
	@JSONField(ordinal = 6)
	private String totalPrice;

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getGnum() {
		return gnum;
	}

	public void setGnum(String gnum) {
		this.gnum = gnum;
	}

	public String getItemNo() {
		return itemNo;
	}

	public void setItemNo(String itemNo) {
		this.itemNo = itemNo;
	}

	public String getQty() {
		return qty;
	}

	public void setQty(String qty) {
		this.qty = qty;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(String totalPrice) {
		this.totalPrice = totalPrice;
	}
}
