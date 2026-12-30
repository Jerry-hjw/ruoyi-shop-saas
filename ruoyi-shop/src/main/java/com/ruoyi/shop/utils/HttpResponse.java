package com.ruoyi.shop.utils;

import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
	
	private String content;
	
	private  Map<String, String> header =new HashMap<String, String>();

	public Map<String, String> getHeader() {
		return header;
	}

	public void setHeader(Map<String, String> header) {
		this.header = header;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

}

