package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;
import java.util.List;

public class InventoryItems implements Serializable {

	private static final long serialVersionUID = -2766651760936362880L;
	
	@JSONField(name = "Items")
	private List<InventoryItemResponse> items;

	public List<InventoryItemResponse> getItems() {
		return items;
	}

	public void setItems(List<InventoryItemResponse> items) {
		this.items = items;
	}

}
