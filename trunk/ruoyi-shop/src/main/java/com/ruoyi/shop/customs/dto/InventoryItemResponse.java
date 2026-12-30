package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class InventoryItemResponse implements Serializable {

	private static final long serialVersionUID = 4415261415734938068L;
	
	/**
	 * 商品编码
	 */
	@JSONField(ordinal = 1)
	private String itemNo;
	
	/**
	 * 商品名称
	 */
	@JSONField(ordinal = 2)
	private String gname;
	
	/**
	 * 库存数量
	 */
	@JSONField(ordinal = 3)
	private String qty;
	
	/**
	 * 物料条码
	 */
	@JSONField(ordinal = 4)
	private String barCode;
	
	/**
	 * 客户货号
	 */
	@JSONField(ordinal = 5)
	private String ecCode;

	public String getItemNo() {
		return itemNo;
	}

	public void setItemNo(String itemNo) {
		this.itemNo = itemNo;
	}

	public String getGname() {
		return gname;
	}

	public void setGname(String gname) {
		this.gname = gname;
	}

	public String getQty() {
		return qty;
	}

	public void setQty(String qty) {
		this.qty = qty;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	public String getEcCode() {
		return ecCode;
	}

	public void setEcCode(String ecCode) {
		this.ecCode = ecCode;
	}

}
