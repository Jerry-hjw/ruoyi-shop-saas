package com.ruoyi.shop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * H5優惠券对象 H5ShopCouponModel
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public class H5ShopCouponModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long historyId;

    private Long couponId;

    private String couponName;

    private BigDecimal couponAmount;

    private BigDecimal couponMinPoint;

    private Date startTime;

    private Date endTime;

    private Integer type;

    private Integer useType;

    private Integer discountType;

    public Long getCouponId() {
        return couponId;
    }

    public void setCouponId(Long couponId) {
        this.couponId = couponId;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public BigDecimal getCouponAmount() {
        return couponAmount;
    }

    public void setCouponAmount(BigDecimal couponAmount) {
        this.couponAmount = couponAmount;
    }

    public BigDecimal getCouponMinPoint() {
        return couponMinPoint;
    }

    public void setCouponMinPoint(BigDecimal couponMinPoint) {
        this.couponMinPoint = couponMinPoint;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getDiscountType() {
        return discountType;
    }

    public void setDiscountType(Integer discountType) {
        this.discountType = discountType;
    }

    public String getCouponName() {
        return couponName;
    }

    public void setCouponName(String couponName) {
        this.couponName = couponName;
    }

    public Integer getUseType() {
        return useType;
    }

    public void setUseType(Integer useType) {
        this.useType = useType;
    }

}
