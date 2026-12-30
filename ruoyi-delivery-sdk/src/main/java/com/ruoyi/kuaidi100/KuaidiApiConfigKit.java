package com.ruoyi.kuaidi100;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>IJPay 让支付触手可及，封装了微信支付、支付宝支付、银联支付等常用的支付方式以及各种常用的接口。</p>
 *
 * <p>不依赖任何第三方 mvc 框架，仅仅作为工具使用简单快速完成支付模块的开发，可轻松嵌入到任何系统里。 </p>
 *
 * <p>IJPay 交流群: 723992875</p>
 *
 * <p>Node.js 版: https://gitee.com/javen205/TNWX</p>
 *
 * <p>QQ 钱包支付常用配置 Kit</p>
 *
 * @author Javen
 */
public class KuaidiApiConfigKit {

    private static final ThreadLocal<String> TL = new ThreadLocal<String>();

    private static final Map<String, KuaidiApiConfig> CFG_MAP = new ConcurrentHashMap<String, KuaidiApiConfig>();
    private static final String DEFAULT_CFG_KEY = "_default_key_";

    /**
     * 添加微信支付配置，每个appId只需添加一次，相同appId将被覆盖
     *
     * @param kuaidiApiConfig 微信支付配置
     * @return {WxPayApiConfig} 微信支付配置
     */
    public static KuaidiApiConfig putApiConfig(KuaidiApiConfig kuaidiApiConfig) {
        if (CFG_MAP.size() == 0) {
            CFG_MAP.put(DEFAULT_CFG_KEY, kuaidiApiConfig);
        }
        return CFG_MAP.put(kuaidiApiConfig.getKey(), kuaidiApiConfig);
    }

    public static KuaidiApiConfig setThreadLocalQqPayApiConfig(KuaidiApiConfig kuaidiApiConfig) {
        if (StrUtil.isNotEmpty(kuaidiApiConfig.getKey())) {
            setThreadLocalAppId(kuaidiApiConfig.getKey());
        }
        return putApiConfig(kuaidiApiConfig);
    }

    public static KuaidiApiConfig removeApiConfig(KuaidiApiConfig kuaidiApiConfig) {
        return removeApiConfig(kuaidiApiConfig.getKey());
    }

    public static KuaidiApiConfig removeApiConfig(String appId) {
        return CFG_MAP.remove(appId);
    }

    public static void setThreadLocalAppId(String appId) {
        if (StrUtil.isEmpty(appId)) {
            appId = CFG_MAP.get(DEFAULT_CFG_KEY).getKey();
        }
        TL.set(appId);
    }

    public static void removeThreadLocalAppId() {
        TL.remove();
    }

    public static String getAppId() {
        String appId = TL.get();
        if (StrUtil.isEmpty(appId)) {

            KuaidiApiConfig kuaidiApiConfig = CFG_MAP.get(DEFAULT_CFG_KEY);
            if(kuaidiApiConfig == null){
                return null;
            }
            appId = kuaidiApiConfig.getKey();
        }
        return appId;
    }

    public static KuaidiApiConfig getQqPayApiConfig() {
        String appId = getAppId();
        if(StringUtils.isEmpty(appId)){
            return null;
        }
        return getApiConfig(appId);
    }

    public static KuaidiApiConfig getApiConfig(String appId) {
        KuaidiApiConfig cfg = CFG_MAP.get(appId);
        if (cfg == null) {
            throw new IllegalStateException("需事先调用 QqPayApiConfigKit.putApiConfig(qqPayApiConfig) 将 appId 对应的 QqPayApiConfig 对象存入，才可以使用 QqPayApiConfigKit.getQqPayApiConfig() 的系列方法");
        }
        return cfg;
    }
}
