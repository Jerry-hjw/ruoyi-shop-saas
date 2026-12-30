/**
 * <p>IJPay 让支付触手可及，封装了微信支付、支付宝支付、银联支付常用的支付方式以及各种常用的接口。</p>
 *
 * <p>不依赖任何第三方 mvc 框架，仅仅作为工具使用简单快速完成支付模块的开发，可轻松嵌入到任何系统里。 </p>
 *
 * <p>IJPay 交流群: 723992875</p>
 *
 * <p>Node.js 版: https://gitee.com/javen205/TNWX</p>
 *
 * <p>Model 公用方法</p>
 *
 * @author Javen
 */
package com.ruoyi.kuaidi100.model;

import com.ruoyi.kuaidi100.KuaidiApiConfig;
import com.ruoyi.kuaidi100.util.MD5Utils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

public class BaseModel {

    /**
     * 构建签名 Map
     *
     * @param model 请求数据
     * @param config
     * @return 构建签名后的 Map
     */
    public Map<String, String> createSign(KuaidiModel model, KuaidiApiConfig config) {
        return createSign(model.getCom(),model.getNum(),model.getPhone(),model.getFrom(),model.getTo(),model.getResultv2(), model.getShow(), model.getOrder(), config.getKey(),config.getCustomer());
    }

    /**
     * 构建签名 Map
     *
     * @return 构建签名后的 Map
     */
    public Map<String, String> createSign(String com, String num, String phone, String from, String to, int resultv2,String show,String order,String key,String customer) {
		StringBuilder param = new StringBuilder("{");
		param.append("\"com\":\"").append(com).append("\"");
		param.append(",\"num\":\"").append(num).append("\"");
		param.append(",\"phone\":\"").append(phone).append("\"");
		param.append(",\"from\":\"").append(from).append("\"");
		param.append(",\"to\":\"").append(to).append("\"");
		if(StringUtils.isNotEmpty(show)){
			param.append(",\"show\":\"").append(show).append("\"");
		}
		if(StringUtils.isNotEmpty(order)){
			param.append(",\"order\":\"").append(order).append("\"");
		}
		if (1 == resultv2) {
			param.append(",\"resultv2\":\"1\"");
		} else {
			param.append(",\"resultv2\":\"0\"");
		}
		param.append("}");

		Map<String, String> params = new HashMap<String, String>();
		params.put("customer", customer);
		String sign = MD5Utils.encode(param + key + customer);
		params.put("sign", sign);
		params.put("param", param.toString());
		System.out.println("query params : " + param);
		return params;
    }

}
