package com.ruoyi.pay.sdk.umf.model;

/**
 * umf token
 *
 * @author yuelong.liang
 */
public class UmfToken  {

    private volatile String token;

    private Integer expiresIn;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }
}
