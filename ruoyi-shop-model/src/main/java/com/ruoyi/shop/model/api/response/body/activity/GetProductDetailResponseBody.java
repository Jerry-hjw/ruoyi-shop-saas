package com.ruoyi.shop.model.api.response.body.activity;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;
import com.ruoyi.shop.model.api.response.body.product.GetProductDetailAttrModel;
import com.ruoyi.shop.model.api.response.body.product.GetProductDetailSkuModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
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

    @ApiModelProperty(value = "品牌ID",example = "1")
    private Long brandId;

    @ApiModelProperty(value = "品牌名称",example = "1")
    private String brandName;

    @ApiModelProperty(value = "品牌图片",example = "1")
    private String brandPic;

    @ApiModelProperty(value = "规格类型",example = "0")
    private Integer specType;

    @ApiModelProperty(value = "限制购买数量",example = "0")
    private Integer limitCount;

    @ApiModelProperty(value = "活动结束时间",example = "0")
    private Date endTime;

    @ApiModelProperty(value = "倒计时",example = "0")
    private Long time;

    @ApiModelProperty(value = "商品sku列表",example = "1")
    List<ProductDetailSkuModel> getProductDetailSkuModelList;

    @ApiModelProperty(value = "计量单位",example = "0")
    private String unit;

    @ApiModelProperty(value = "销量", example = "100")
    private Integer sales;

}
