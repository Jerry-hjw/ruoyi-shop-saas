package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class InventoryItemRequest implements Serializable {

	private static final long serialVersionUID = -7181403132120384130L;
	
	/**
	 * 商品编码/客户条码,必填
	 */
	@JSONField(ordinal = 1)
	private String itemNo;
	
	/**
	 * 物料条码，可以为""
	 */
	@JSONField(ordinal = 2)
	private String barCode;

	public String getItemNo() {
		return itemNo;
	}

	public void setItemNo(String itemNo) {
		this.itemNo = itemNo;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

}
