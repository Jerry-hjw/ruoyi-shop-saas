package com.ruoyi.common.core.domain.model;

/**
 * 酒微仓APP用户
 *
 * @author Ben.
 */
public class MarketAppUser {
    /**
     * 用户所选街市ID
     */
    private String streetId;

    public MarketAppUser() {
    }

    public MarketAppUser(String streetId) {
        this.streetId = streetId;
    }

    public String getStreetId() {
        return streetId;
    }

    public void setStreetId(String streetId) {
        this.streetId = streetId;
    }
}
