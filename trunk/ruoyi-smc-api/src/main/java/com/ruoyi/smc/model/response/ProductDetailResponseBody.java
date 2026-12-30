package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.api.response.body.product.GetProductDetailAttrModel;
import com.ruoyi.shop.model.api.response.body.product.GetProductDetailSkuModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "id",example = "1")
    private Long id;

    @ApiModelProperty(value = "商品仓库类型",example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "商品图片相册",example = "逗号分隔")
    private String[] album;

    @ApiModelProperty(value = "商品名称",example = "8848钛合金手机")
    private String name;

    @ApiModelProperty(value = "商品副标题",example = "8848尽享富贵人生")
    private String subTitle;

    @ApiModelProperty(value = "商品详情",example = "html")
    private String detailHtml;

    @ApiModelProperty(value = "会员价格",example = "8848.00")
    private BigDecimal price;

    @ApiModelProperty(value = "加盟价")
    private BigDecimal franchiseePrice;

    @ApiModelProperty(value = "原价",example = "8848.00")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "佣金",example = "8848.00")
    private BigDecimal commissionPrice;

    @ApiModelProperty(value = "预计税费",example = "8848.00")
    private BigDecimal tax;

    @ApiModelProperty(value = "商品总库存",example = "8848.00")
    private Long stockQuantity;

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

    @ApiModelProperty(value = "单位",example = "0")
    private String unit;

    @ApiModelProperty(value = "复合商品单位数量", example = "100")
    private Integer combinStock;

    @ApiModelProperty(value = "销量", example = "100")
    private Integer sale;

    @ApiModelProperty(value = "是否为珍藏品",example = "0-是 1-不是")
    private Integer isCollection;

}
