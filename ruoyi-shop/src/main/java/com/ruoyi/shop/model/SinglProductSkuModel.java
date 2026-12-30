package com.ruoyi.shop.model;

import java.math.BigDecimal;
import java.util.List;

public class SinglProductSkuModel {

    /**
     *
     */
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 零售价
     */
    private BigDecimal originalPrice;
    /**
     * 单位
     */
    private String unit;

    /**
     * 规格详情列表
     */
    private List<SinglProductSkuDetailModel> singlProductSkuDetailModels;

    /**
     * 规格类型
     */
    private Integer specType;

    private BigDecimal costPrice;

    /**
     * 是否需要重新生成商品编码 （0：不是，1：是）
     */
    private Integer isRegenerateCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public List<SinglProductSkuDetailModel> getSinglProductSkuDetailModels() {
        return singlProductSkuDetailModels;
    }

    public void setSinglProductSkuDetailModels(List<SinglProductSkuDetailModel> singlProductSkuDetailModels) {
        this.singlProductSkuDetailModels = singlProductSkuDetailModels;
    }

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

    public Integer getSpecType() {
        return specType;
    }

    public void setSpecType(Integer specType) {
        this.specType = specType;
    }

	public BigDecimal getCostPrice() {
		return costPrice;
	}

	public void setCostPrice(BigDecimal costPrice) {
		this.costPrice = costPrice;
	}

    public Integer getIsRegenerateCode() {
        return isRegenerateCode;
    }

    public void setIsRegenerateCode(Integer isRegenerateCode) {
        this.isRegenerateCode = isRegenerateCode;
    }
}
