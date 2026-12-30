package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

public class InquireInventoryResponse implements Serializable {

	private static final long serialVersionUID = -7449104358607356639L;
	
	/**
	 * 物料List对象
	 */
	@JSONField(name = "Items")
	private List<InventoryItemResponse> inventoryItemResponses;

	public List<InventoryItemResponse> getInventoryItemResponses() {
		return inventoryItemResponses;
	}

	public void setInventoryItemResponses(List<InventoryItemResponse> inventoryItemResponses) {
		this.inventoryItemResponses = inventoryItemResponses;
	}
}
