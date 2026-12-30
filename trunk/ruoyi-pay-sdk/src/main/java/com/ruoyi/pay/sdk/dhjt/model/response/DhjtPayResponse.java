package com.ruoyi.pay.sdk.dhjt.model.response;

import lombok.Data;

@Data
public class DhjtPayResponse {
	
	private boolean success = true;
	
	private String merOrderId;
	
	private String msg;

    private String url;
}
