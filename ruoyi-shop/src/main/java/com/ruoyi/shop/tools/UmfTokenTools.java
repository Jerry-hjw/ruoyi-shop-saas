package com.ruoyi.shop.tools;

import com.ruoyi.pay.sdk.umf.config.UmfConfig;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.AccessToken;
import com.ruoyi.pay.sdk.umf.model.response.OauthRequest;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UmfTokenTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private OauthRequest oauthRequest;

    @Autowired
    private UmfConfig umfConfig;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private UmfToken umfToken;

    public UmfToken getUmfToken(){
        this.setUmfConfig();
        AccessToken accessToken = GsonUtils.jsonToObject(HttpUtils.doPost(UmfUrlUtils.getOauthAuthorize(), GsonUtils.objectToJson(oauthRequest)), AccessToken.class);
        logger.info("umf access token: " + accessToken.getAccessToken());

        UmfToken umfToken = new UmfToken();
        umfToken.setToken(accessToken.getAccessToken());
        umfToken.setExpiresIn(accessToken.getExpiresIn());
        this.umfToken = umfToken;
        return umfToken;
    }

    //将回调地址传到umfconfig中
    public void setUmfConfig(){
        this.umfConfig.setNotifyUrl(sysConfigService.getConfigValueByConfigKey("umf.frontend.url"),
                sysConfigService.getConfigValueByConfigKey("umf.backend.url"),
                sysConfigService.getConfigValueByConfigKey("umf.customs.notify.url"),
                sysConfigService.getConfigValueByConfigKey("umf.notify.refund.url"),
                sysConfigService.getConfigValueByConfigKey("umf.notify.wx.url"));
    }

}
