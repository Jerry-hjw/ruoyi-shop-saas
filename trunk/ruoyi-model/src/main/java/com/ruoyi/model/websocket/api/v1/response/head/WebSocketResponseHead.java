package com.ruoyi.model.websocket.api.v1.response.head;


import com.ruoyi.model.websocket.api.v1.WebSocketHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础响应头信息
 *
 * @author Ben.
 *
 */
public class WebSocketResponseHead extends WebSocketHead {
	/**
	 * 响应码
	 */
	@ApiModelProperty(value = "响应码", required = true, example = "00")
	protected String code;
	/**
	 * 响应信息
	 */
	@ApiModelProperty(value = "响应信息", required = true, example = "success")
	protected String message;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return "ResponseHead [code=" + code + ", message=" + message + "]";
	}

}
