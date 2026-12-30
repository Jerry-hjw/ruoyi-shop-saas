
package com.ruoyi.kuaidi100;

import com.alibaba.fastjson.JSON;
import com.ijpay.core.kit.HttpKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * <p>IJPay 让支付触手可及，封装了微信支付、支付宝支付、银联支付等常用的支付方式以及各种常用的接口。</p>
 *
 * <p>不依赖任何第三方 mvc 框架，仅仅作为工具使用简单快速完成支付模块的开发，可轻松嵌入到任何系统里。 </p>
 *
 * <p>IJPay 交流群: 723992875</p>
 *
 * <p>Node.js 版: https://gitee.com/javen205/TNWX</p>
 *
 * <p>QQ 钱包支付 API</p>
 *
 * @author Javen
 */
public class KuaidiApi {

    private static final Logger logger = LoggerFactory.getLogger(KuaidiApi.class);

//	/*
//	 * 实时查询请求地址
//	 */
//	private static final String SYNQUERY_URL = "http://poll.kuaidi100.com/poll/query.do";


    /**
     * 提交快递实时查询
     *
     * @param params 请求参数
     * @return {@link String} 请求返回的结果
     */
//    public static String synQueryData(Map<String, String> params) {
//        return doPost(SYNQUERY_URL,params);
//    }


    public static String doPost(String url, Map<String, String> params) {
        logger.info("----------------------------------- KuaidiApi url:"+url);
        logger.info("----------------------------------- KuaidiApi params:"+ JSON.toJSONString(params));
        String result = HttpKit.getDelegate().post(url, KuaidiKit.toParamStr(params));
        logger.info("----------------------------------- KuaidiApi result:"+ result);
        return result;
    }

}
