package com.ruoyi.model.websocket.api.v1;

import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础头信息
 *
 * @author Ben.
 *
 */
public class WebSocketHead {
	/**
	 * 请求id
	 */
	@ApiModelProperty(value = "请求ID，匹配响应", required = true, example = "5E5AAB77-65FF-4E39-B96B-8B89A92F79F5")
	protected String requestId;

	/**
	 * 版本号
	 */
	@ApiModelProperty(value = "版本号", required = true, example = "1.0.0")
	protected String version;

	/**
	 * 请求类型
	 */
	@ApiModelProperty(value = "请求类型", required = true, example = "connect")
	protected String type;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "WebSocketHead [requestId=" + requestId + ", version=" + version + ", type=" + type + "]";
	}

}
