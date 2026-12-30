package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Data
public class ErpPurchaseOrderDetailModel {


    private Integer pageSize;


    private Integer pageNum;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品单位
     */
    private String unitName;

    /**
     * 商品规格
     */
    private String spData;

    /**
     * 商品规格
     */
    private String spDataName;

    /**
     * 商品编码
     */
    private String productSn;

    /**
     * 采购单详情id
     */
    private Long id;

    /**
     * 采购单id
     */
    @Excel(name = "采购单id")
    private Long purchaseId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long productSkuId;

    /**
     * 采购数量
     */
    @Excel(name = "采购数量")
    private Integer purchaseQuantity;

    /**
     * 采购价 折扣单价 = price（原价） * 折扣
     */
    @Excel(name = "折扣采购价")
    private BigDecimal purchasePrice;

    /**
     * 采购价
     */
    @Excel(name = "原币采购价")
    private BigDecimal price;

    //结算单价 = 折扣单价（purchasePrice） * 汇率
    private BigDecimal transactionPrice;

    /**
     * 单支采购价
     */
    private BigDecimal singlePrice;


    /**
     * 箱装采购价
     */
    private BigDecimal boxPrice;

    /**
     * 采购币别
     */
    @Excel(name = "采购币别")
    private String currency;

    /**
     * 采购汇率
     */
    @Excel(name = "采购汇率")
    private BigDecimal exchangeRate;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * 剩余数量
     */
    @Excel(name = "未进仓数量")
    private Integer remainQuantity;


    /**
     * 已完成数量
     */
    @Excel(name = "已进仓数量")
    private Integer completeQuantity;

    /**
     * 供应商Id
     */
    private Integer supplierId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createBeginTime;

    /**
     * 创建结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    /**
     * 提货状态（0：未提货；1：已提货）
     */
    private Integer deliveryStatus;

    private String deliveryStatusStr;

    //折扣单价
    private BigDecimal discountPrice;

    private BigDecimal discountPercentage;

    //单支税金
    private BigDecimal tariffAmount;

    //小计金额（原价） = purchasePrice * 数量   price（原价） * 折扣
    private BigDecimal sumPrice;

    //结算单价 * 数量
    private BigDecimal sumPurchasePrice;

    //总税金
    private BigDecimal sumTariffAmount;

    //包装数量
    private Integer packingQty;

    //已送货数
    private Integer deliveryQuantity;

    /**
     * 是否为多规格商品
     * true 多规格商品
     * false 非多规格商品
     */
    private boolean isHaveSku;

    /**
     * 是否可拆装
     * 0 - 不可拆装，1 - 可拆装（复合商品）
     */
    private Integer isRemovable;

    private List<Long> queryProductIdList;

    //是否可拆装 0-- 否 1--是
    private Integer productIsRemovable;

    //数量小计
    private String count;

    public void calSumAmt() {
        BigDecimal purchaseQty = new BigDecimal(purchaseQuantity);
        sumPrice = purchasePrice.multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
        sumPurchasePrice = transactionPrice.multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
        sumTariffAmount = tariffAmount.multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
    }

    public void calSumAmtTwo(BigDecimal exchangeRate, BigDecimal discountPercentage) {
        BigDecimal purchaseQty = new BigDecimal(purchaseQuantity);
        sumPrice = price.multiply(purchaseQty).multiply(discountPercentage).setScale(2, RoundingMode.HALF_UP);
        sumPurchasePrice = sumPrice.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
        sumTariffAmount = tariffAmount.multiply(purchaseQty).setScale(2, RoundingMode.HALF_UP);
    }

    //采购单类型  0：采购单  1：内部采购单
    private Integer purchaseType;
}
