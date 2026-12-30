package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class ProductExportModel {

    @Excel(name = "id",sort = 1)
    private Long id;

    @Excel(name = "商品编号",sort = 2)
    private Long productId;

//    @Excel(name = "商品类型",readConverterExp = "0=单品,1=套装",sort = 1)
    private Integer productType;

    @Excel(name = "商品名称",sort = 3)
    private String name;

//    @Excel(name = "品牌名称",sort = 1)
    private String brandName;

    @Excel(name = "会员价",sort = 6)
    private String price;

    @Excel(name = "零售价",sort = 5)
    private String originalPrice;

    @Excel(name = "初级加盟价格",sort = 7)
    private String agentPrice;

    @Excel(name = "高级加盟价格",sort = 8)
    private String secAgentPrice;

    @Excel(name = "区域加盟价格",sort = 9)
    private String regionalAgentPrice;

    @Excel(name = "省级加盟价格",sort = 10)
    private String provincialAgentPrice;

    @Excel(name = "商品货号",sort = 4)
    private String productSn;

//    @Excel(name = "排序",sort = 1)
    private Long sort;

//    @Excel(name = "总销量",sort = 1)
    private String sale;

//    @Excel(name = "保税仓销量",defaultValue = "0")
    private Long bondedSale;

//    @Excel(name = "国内仓销量",defaultValue = "0")
    private Long domesticSale;

//    @Excel(name = "国外仓销量",defaultValue = "0")
    private Long overseasSale;


    @Excel(name = "仓库类型",readConverterExp = "0=保税仓,1=国内仓,2=海外仓",sort = 2)
    private Integer warehouseType;

    @Excel(name = "上架状态",readConverterExp = "0=下架,1=上架",sort = 12)
    private Integer status;
}
