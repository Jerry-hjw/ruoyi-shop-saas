package com.ruoyi.common.enums;

/**
 * 账户类型
 */
public enum ForeignSyncTypeEnum {

	//
	REGISTER_MEMBER(1, "注册会员"),
	EDIT_MEMBER(2, "修改会员信息"),
	SAVE_DISTRIBUTOR(3, "新增分销商"),
	EDIT_BANK_ACCOUNT(4, "修改银行信息"),
	SAVE_CODE_ORIGIN_WINERY(5, "新增酒庄编码"),
	EDIT_CODE_ORIGIN_WINERY(6, "修改酒庄编码"),
	EDIT_DISTRIBUTOR(7, "修改分销商"),
	CHANGE_DISTRIBUTOR_STATUS(8, "改变分销商状态"),
	APPROVE_DISTRIBUTOR(9, "审批分销商"),
	MODIFY_DEVICE_TOKEN(10, "修改用户deviceToken"),
	SAVE_PROMOTER(11, "新增销售员"),
	CHANGE_PROMOTER_STATUS(12, "改变销售员状态"),
	;

	private Integer code;

	private String name;

	ForeignSyncTypeEnum(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

//	/**
//	 * 如果传入的 code 为空, 则默认为商户账户
//	 *
//	 * @param code code
//	 * @return AccountTypeEnum
//	 */
//	public static ForeignSyncTypeEnum convert(Integer code) {
//		for (ForeignSyncTypeEnum accountTypeEnum : values()) {
//			if (accountTypeEnum.code.equals(code)) {
//				return accountTypeEnum;
//			}
//		}
//		return null;
//	}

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
	}}
