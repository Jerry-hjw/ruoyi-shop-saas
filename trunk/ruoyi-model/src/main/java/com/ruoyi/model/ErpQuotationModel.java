package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:14-13:07
 */
@Data
public class ErpQuotationModel implements Serializable {

    /**
     * 主键id
     */
    @Excel(name = "id")
    private Long id;


    private Long quotationId;


    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;


    /**
     * 供应商id
     */
    @Excel(name = "供应商id")
    private Long supplierId;


    /**
     * 报价币种
     */
    @Excel(name = "报价币种")
    private String currency;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String remark;

    /**
     * 拒绝理由
     */
    private String rejectReason;

    /**
     * 附件
     */
    @Excel(name = "附件")
    private String accessory;


    /**
     * 换算汇率
     */
    @Excel(name = "换算汇率")
    private BigDecimal rate;

    /**
     * 原价
     */
    @Excel(name = "原价")
    private BigDecimal beforePrice;

    /**
     * 报价
     */
    @Excel(name = "报价")
    private BigDecimal price;

    /**
     * 创建人
     */
    @Excel(name = "创建人", readConverterExp = "s=ys_user")
    private Long creator;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人
     */
    @Excel(name = "审批人", readConverterExp = "s=ys_user")
    private Long approver;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    @Excel(name = "规格Id")
    private Long skuStockId;

    /**
     * 规格
     */
    @Excel(name = "规格")
    private String spData;

    /**
     * 创建起始时间
     */

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createBeginTime;

    /**
     * 创建结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 报价月份
     */
    private String quotationMonth;

    /**
     * 有效天数
     */
    private Integer days;

    /**
     * 仓库类型
     */
    private String warehouseType;

    //报价单详细
    private List<ErpQuotationDetailModel> shopProductList;
    private String shopProductListJson;

    /**
     * 是否可拆装
     * 0 - 不可拆装，1 - 可拆装（复合商品）
     */
    private Integer isRemovable;


    private List<Long> queryProductIdList;

    private BigDecimal enPrimeurPrice;

    /**
     * 审核状态
     */
    private Integer approveStatus;

    //包装数量
    private Integer packingQty;

    private Integer pageSize;

    private Integer pageNum;

    /**
     * 单支报价
     */
    private BigDecimal singlePrice;


    /**
     * 箱装报价
     */
    private BigDecimal boxPrice;


}
