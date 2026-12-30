package com.ruoyi.kuaidi100;

import java.net.URLEncoder;
import java.util.Map;

public class KuaidiKit {


	/**
	 * 将map转为可以post指定的字符串
	 */
	public static String toParamStr(Map<String, String> params){
		StringBuilder builder = new StringBuilder();
		try {
			for (Map.Entry<String, String> param : params.entrySet()) {
				if (builder.length() > 0) {
					builder.append('&');
				}
				builder.append(param.getKey());
				builder.append('=');
				builder.append(param.getValue());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return builder.toString();
	}

}
