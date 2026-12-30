package com.ruoyi.shop.common.enums;

/**
 * 订单表保管状态枚举类
 *
 * @author yuelong.liang
 */
public enum ApplyToCustomsEnum {

	// 未报关
	NOT_APPLY_TO_CUSTOMS(0, "支付未报关"),
	// 报关中
	IN_APPLY_TO_CUSTOMS(1, "支付报关中"),
	// 报关成功
	APPLY_TO_CUSTOMS_SUCCESS(2, "支付报关成功"),
	// 报关失败
	APPLY_TO_CUSTOMS_FAILED(3, "支付报关失败");

	ApplyToCustomsEnum(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

	private Integer code;

	private String name;

	/**
	 * 默认返回支付未报关
	 *
	 * @param code code
	 * @return ApplyToCustomsEnum
	 */
	public static ApplyToCustomsEnum convert(Integer code) {
		for (ApplyToCustomsEnum applyToCustomsEnum : values()) {
			if (applyToCustomsEnum.getCode().equals(code)) {
				return applyToCustomsEnum;
			}
		}
		return NOT_APPLY_TO_CUSTOMS;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
