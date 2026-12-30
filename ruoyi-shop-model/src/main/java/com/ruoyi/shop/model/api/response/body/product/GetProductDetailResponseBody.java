package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetProductDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "id",example = "1")
    private Long id;

    @ApiModelProperty(value = "商品仓库id",example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "商品图片",example = "/home/ruoyi/8848.jpg")
    private String pic;

    @ApiModelProperty(value = "商品名称",example = "8848钛合金手机")
    private String name;

    @ApiModelProperty(value = "商品副标题",example = "8848尽享富贵人生")
    private String subTitle;

    @ApiModelProperty(value = "商品详情",example = "8848尽享富贵人生")
    private String detailHtml;

    @ApiModelProperty(value = "商品价格",example = "8848.00")
    private BigDecimal price;

    @ApiModelProperty(value = "商品零售价",example = "8848.00")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "预计税费",example = "8848.00")
    private BigDecimal tax;

    @ApiModelProperty(value = "商品总库存",example = "8848.00")
    private Long stock;

    @ApiModelProperty(value = "商品类型列表",example = "8848.00")
    private List<GetProductDetailAttrModel> getProductDetailAttrModelList;

    @ApiModelProperty(value = "品牌ID",example = "1")
    private Long brandId;

    @ApiModelProperty(value = "品牌名称",example = "1")
    private String brandName;

    @ApiModelProperty(value = "品牌图片",example = "1")
    private String brandPic;

    @ApiModelProperty(value = "规格类型",example = "0")
    private Integer specType;

    @ApiModelProperty(value = "商品sku列表",example = "1")
    private List<GetProductDetailSkuModel> getProductDetailSkuModelList;

    @ApiModelProperty(value = "上架状态",example = "0")
    private Integer status;

    @ApiModelProperty(value = "计量单位",example = "0")
    private String unit;

    @ApiModelProperty(value = "加盟商类型", example = "0")
    private Integer franchiseeType;

    @ApiModelProperty(value = "销量", example = "100")
    private Integer sale;

    @ApiModelProperty(value = "关联商品商品列表",example = "1")
    private List<GetProductSearchModel> getProductSearchModelList;

    @ApiModelProperty(value = "是否存在关联商品（0：不存在；1：存在）",example = "0：不存在；1：存在")
    private Integer isExistAssociation;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getDetailHtml() {
        return detailHtml;
    }

    public void setDetailHtml(String detailHtml) {
        this.detailHtml = detailHtml;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Long getStock() {
        return stock;
    }

    public void setStock(Long stock) {
        this.stock = stock;
    }

    public List<GetProductDetailAttrModel> getGetProductDetailAttrModelList() {
        return getProductDetailAttrModelList;
    }

    public void setGetProductDetailAttrModelList(List<GetProductDetailAttrModel> getProductDetailAttrModelList) {
        this.getProductDetailAttrModelList = getProductDetailAttrModelList;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getBrandPic() {
        return brandPic;
    }

    public void setBrandPic(String brandPic) {
        this.brandPic = brandPic;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public List<GetProductDetailSkuModel> getGetProductDetailSkuModelList() {
        return getProductDetailSkuModelList;
    }

    public void setGetProductDetailSkuModelList(List<GetProductDetailSkuModel> getProductDetailSkuModelList) {
        this.getProductDetailSkuModelList = getProductDetailSkuModelList;
    }

    public Integer getSpecType() {
        return specType;
    }

    public void setSpecType(Integer specType) {
        this.specType = specType;
    }

    public Integer getSale() {
        return sale;
    }

    public void setSale(Integer sale) {
        this.sale = sale;
    }
}
