package com.ruoyi.shop.model.api.response.body;


import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel
public class BrandProductModel {
    /** 主键 */
    @ApiModelProperty(value = "商品唯一标识",example = "1")
    private Long id;

    /** 品牌ID */
    @ApiModelProperty(value = "品牌唯一标识",example = "1")
    private Long brandId;

    /** 商品种类ID */
    @ApiModelProperty(value = "商品种类ID",example = "1")
    private Long productCategoryId;


    /** 商品属性类别ID */
    @ApiModelProperty(value = "商品属性类别ID",example = "1")
    private Long productAttributeCategoryId;

    /** 名称 */
    @ApiModelProperty(value = "商品名称",example = "口红")
    private String name;

    /** 图片 */
    @ApiModelProperty(value = "商品图片",example = "")
    private String pic;

    /** 货号 */
    @ApiModelProperty(value = "货号",example = "1")
    private String productSn;

    /** 销量 */
    @ApiModelProperty(value = "销量",example = "1")
    private Long sale;

    /** 价格 */
    @ApiModelProperty(value = "价格",example = "0.01")
    private BigDecimal price;


    /** 副标题 */
    @ApiModelProperty(value = "副标题",example = "好看的口红")
    private String subTitle;

    /** 商品描述 */
    @ApiModelProperty(value = "副标题",example = "超好看的口红")
    private String description;

    /** 零售价 */
    @ApiModelProperty(value = "零售价",example = "0.01")
    private BigDecimal originalPrice;



    /** 品牌名称 */
    @ApiModelProperty(value = "品牌名称",example = "圣罗兰")
    private String brandName;

    /** 商品分类名称 */
    @ApiModelProperty(value = "商品分类名称",example = "化妆品")
    private String productCategoryName;

}
