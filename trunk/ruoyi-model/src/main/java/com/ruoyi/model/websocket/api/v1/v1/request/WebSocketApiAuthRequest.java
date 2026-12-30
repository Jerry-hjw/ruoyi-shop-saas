package com.ruoyi.model.websocket.api.v1.v1.request;


import com.ruoyi.model.websocket.api.v1.v1.request.body.WebSocketRequestBody;
import com.ruoyi.model.websocket.api.v1.v1.request.head.WebSocketRequestAuthHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础请求数据模型(已认证即包含token)
 *
 * @author Ben.
 *
 */
public class WebSocketApiAuthRequest<Body extends WebSocketRequestBody> {

	/**
	 * 基础请求头信息
	 */
	@ApiModelProperty(value = "基础请求头信息", required = true)
	protected WebSocketRequestAuthHead head;

	/**
	 * 基础请求业务数据
	 */
	@ApiModelProperty(value = "请求业务数据", required = true)
	protected Body body;

	public WebSocketRequestAuthHead getHead() {
		return head;
	}

	public void setHead(WebSocketRequestAuthHead head) {
		this.head = head;
	}

	public Body getBody() {
		return body;
	}

	public void setBody(Body body) {
		this.body = body;
	}

	@Override
	public String toString() {
		return "BaseAuthRequest [head=" + head + "]";
	}

}
