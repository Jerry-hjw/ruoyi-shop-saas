package com.ruoyi.pay.sdk.wx.enums;

/**
 * 微信 token 获取
 * 返回码说明
 *
 * @author yuelong.liang
 */
public enum WxTokenReturnCodeEnum {

	// 系统繁忙
	SYSTEM_BUSY(-1),
	// 请求成功
	SUCCESS(0),
	// AppSecret错误或者AppSecret不属于这个公众号，请开发者确认AppSecret的正确性
	CODE_40001(40001),
	// 请确保grant_type字段值为client_credential
	CODE_40002(40002),
	// 调用接口的IP地址不在白名单中，请在接口IP白名单中进行设置。（小程序及小游戏调用不要求IP地址在白名单内。）
	CODE_40164(40164);

	private Integer code;

	WxTokenReturnCodeEnum(Integer code) {
		this.code = code;

	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

}
