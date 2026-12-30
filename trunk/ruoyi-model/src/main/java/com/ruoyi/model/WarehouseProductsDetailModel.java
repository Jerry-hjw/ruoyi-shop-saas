package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class WarehouseProductsDetailModel implements Serializable {
    private static final long serialVersionUID = 1L;

    @Excel(name = "进仓单号")
    private Long stockInId;

    @Excel(name = "ID")
    private Long id;

    /**
     * 仓库
     */
    @Excel(name = "仓库")
    private String warehouse;

    /**
     * 子仓库名称
     */
    @Excel(name = "子仓库")
    private String warehouseSubName;

    /**
     * 商品分类名称
     */
    @Excel(name = "商品分类名称")
    private String productCategoryName;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    /**
     * 供应商
     */
    @Excel(name = "供应商")
    private String supplier;
    /**
     * 规格
     */
    @Excel(name = "规格")
    private String productSku;

    /**
     * 计量单位
     */
    @Excel(name = "计量单位")
    private String unit;

    /**
     * 商品进货价
     */
    @Excel(name = "商品进货价")
    private BigDecimal inPrice;

    /**
     * 商品成本价
     */
    //@Excel(name = "商品成本价")
    private BigDecimal costPrice;

    /**
     * 单支成本价
     */
    //@Excel(name = "单支成本价")
    private BigDecimal singleCostPrice;

    /**
     * 商品类型：0:普通商品 1:精选活动商品 2:秒杀商品 3:套装拆装商品 4:套装商品
     */
    @Excel(name = "商品类型", readConverterExp = "0=普通商品,1=精选活动商品,2=秒杀商品,3=套装组装商品")
    private Integer warehouseProductType;

    /**
     * 状态
     */
    @Excel(name = "状态", readConverterExp = "-1=未入仓,0=待销售,1=已冻结,2=待出货,3=已出货,4=已报损,5=已被组装,6=已被组装")
    private Integer status;

    /**
     * 清算状态
     */
    @Excel(name = "清算状态", readConverterExp = "0=未清算,1=已清算,2=不清算,3=待清算,4=清算中")
    private Integer settleStatus;

    @Excel(name = "货位号")
    private String itemNo;

    /**
     * 商品编号
     */
    @Excel(name = "商品编号")
    private Long productId;

    /**
     * 商品RFID编码
     */
    @Excel(name = "RFID")
    private String rfid;

    /**
     * 商品编码
     */
    @Excel(name = "商品编码")
    private String productCode;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 进仓时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "进仓时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date stockInTime;

    /**
     * 销售时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "销售时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date salesTime;

    /**
     * 打印状态： 0：打印中, 1：打印成功, 2：打印失败
     */
    @Excel(name = "打印状态", readConverterExp = "-1=未打印,0=打印中,1=打印成功,2=打印失败")
    private Integer printStatus;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 商品进货币种
     */
    private String inCurrency;


    /**
     * 商品成本价币种
     */
    private String costPriceCurrency;

    /**
     * 月结单号
     */
    private String monthlyInvoiceNo;

    /**
     * 重打标签时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date retypeTime;

    /**
     * 重打标记: 0：否, 1：是
     */
    private Integer retypeStatus;

    /**
     * 商品类型
     */
    private Integer productType;

    /**
     * 供应商id
     */
    private Long supplierId;


    /**
     * 标签类型
     */
    private Integer printLabelType;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    private List<Long> ids;

    /**
     * 商品分类ID
     */
    private String productCategoryId;

    private List<Integer> statuss;

    private Integer combineStock;
    private Integer isReplace;

}
