package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopDistributor;

public class ShopDistributorForm extends ShopDistributor {

	private Long shopMemberId;

	/**
	 * 提交类型 0：审核 1：修改
	 */
	private Integer submitType;

	public Long getShopMemberId() {
		return shopMemberId;
	}

	public void setShopMemberId(Long shopMemberId) {
		this.shopMemberId = shopMemberId;
	}

	public Integer getSubmitType() {
		return submitType;
	}

	public void setSubmitType(Integer submitType) {
		this.submitType = submitType;
	}
}
