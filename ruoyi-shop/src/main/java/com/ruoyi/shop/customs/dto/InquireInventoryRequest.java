package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

public class InquireInventoryRequest implements Serializable {

	private static final long serialVersionUID = 5410091340091606735L;

	/**
	 * 物料List对象
	 */
	@JSONField(name = "Items")
	private List<InventoryItemRequest> inventoryItemRequests;

	public List<InventoryItemRequest> getInventoryItemRequests() {
		return inventoryItemRequests;
	}

	public void setInventoryItemRequests(List<InventoryItemRequest> inventoryItemRequests) {
		this.inventoryItemRequests = inventoryItemRequests;
	}
	
}
