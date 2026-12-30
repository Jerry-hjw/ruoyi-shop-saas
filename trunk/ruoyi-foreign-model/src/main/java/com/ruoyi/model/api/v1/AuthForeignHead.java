package com.ruoyi.model.api.v1;

import com.ruoyi.common.annotation.Signature;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础头信息(已认证即包含Header)
 *
 * @author Ben.
 *
 */
public class AuthForeignHead extends Head {

	/**
	 *签名
	 */
	@ApiModelProperty(value = "签名", required = true)
	protected String sign;

	@Signature
	@ApiModelProperty(value = "平台ID")
	private Long platformId;

	public String getSign() {
		return sign;
	}

	public void setSign(String sign) {
		this.sign = sign;
	}

	public Long getPlatformId() {
		return platformId;
	}

	public void setPlatformId(Long platformId) {
		this.platformId = platformId;
	}

	@Override
	public String toString() {
		return "AuthForeignHead [Header=" + sign + "]";
	}

}
