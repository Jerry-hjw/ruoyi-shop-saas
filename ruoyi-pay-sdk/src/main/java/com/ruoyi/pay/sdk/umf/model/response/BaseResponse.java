package com.ruoyi.pay.sdk.umf.model.response;


import com.ruoyi.pay.sdk.umf.enums.UmfLinkNameEnums;
import com.ruoyi.pay.sdk.umf.model.meta.BaseMeta;
import com.umf.api.payments.Link;

import java.util.List;

public abstract class BaseResponse {

	private List<Link> links;


	/**
	 * 原始请求数据
	 */
	private String originRequest;
	/**
	 * 原始响应数据
	 */
	private String originResponse;

	public abstract BaseMeta getMeta();

	public boolean isSuccess() {
		return this.getMeta() != null && "0000".equals(this.getMeta().getRetCode());
	}

	public List<Link> getLinks() {
		return links;
	}

	public void setLinks(List<Link> links) {
		this.links = links;
	}

	public Link getLink(String linkRef) {
		for (Link link : links) {
			if (link.getRef().equals(linkRef)) {
				return link;
			}
		}
		return null;
	}

	public Link getLink(UmfLinkNameEnums linkNameEnum) {
		if (linkNameEnum == null) {
			return null;
		}
		return this.getLink(linkNameEnum.getRef());
	}

	public String getLinkHref(UmfLinkNameEnums linkNameEnums) {
		return getLink(linkNameEnums).getHref();
	}

	public String getOriginRequest() {
		return originRequest;
	}

	public void setOriginRequest(String originRequest) {
		this.originRequest = originRequest;
	}

	public String getOriginResponse() {
		return originResponse;
	}

	public void setOriginResponse(String originResponse) {
		this.originResponse = originResponse;
	}

	@Override
	public String toString() {
		return originResponse;
	}
}
