package com.ruoyi.shop.form;

import lombok.Data;

@Data
public class ShopCouponForm {

	private Long memberId;

	private Integer useStatus;

	private Integer couponStatus;

	private Integer[] platform;

}
