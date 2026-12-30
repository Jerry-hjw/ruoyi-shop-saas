package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 商城税率模板对象 shop_rate
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_rate")
@KeySequence(value = "seq_shop_rate")
public class ShopRate implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 税率模板类型ID */
    @Excel(name = "税率模板类型ID")
    private Long rateTemplateId;

    /** 保税仓关税税率折扣 */
    @Excel(name = "保税仓关税税率折扣")
    private String bondedTariffRateDiscount;

    /** 保税仓增值税税率 */
    @Excel(name = "保税仓增值税税率")
    private String bondedVatRate;

    /** 保税仓增值税税率折扣 */
    @Excel(name = "保税仓增值税税率折扣")
    private String bondedVatRateDiscount;

    /** 保税仓消费税税率 */
    @Excel(name = "保税仓消费税税率")
    private String bondedConsumptionRate;

    /** 保税仓消费税税率折扣 */
    @Excel(name = "保税仓消费税税率折扣")
    private String bondedConsumptionRateDiscount;

    /** 国内仓关税税率 */
    @Excel(name = "国内仓关税税率")
    private String domesticTariffRate;

    /** 国内仓关税税率折扣 */
    @Excel(name = "国内仓关税税率折扣")
    private String domesticTariffRateDiscount;

    /** 国内仓增值税税率 */
    @Excel(name = "国内仓增值税税率")
    private String domesticVatRate;

    /** 国内仓增值税税率折扣 */
    @Excel(name = "国内仓增值税税率折扣")
    private String domesticVatRateDiscount;

    /** 国内仓消费税税率 */
    @Excel(name = "国内仓消费税税率")
    private String domesticConsumptionRate;

    /** 国内仓消费税税率折扣 */
    @Excel(name = "国内仓消费税税率折扣")
    private String domesticConsumptionRateDiscount;

    /** 海外仓关税税率 */
    @Excel(name = "海外仓关税税率")
    private String overseasTariffRate;

    /** 海外仓关税税率折扣 */
    @Excel(name = "海外仓关税税率折扣")
    private String overseasTariffRateDiscount;

    /** 海外仓增值税税率 */
    @Excel(name = "海外仓增值税税率")
    private String overseasVatRate;

    /** 海外仓增值税税率折扣 */
    @Excel(name = "海外仓增值税税率折扣")
    private String overseasVatRateDiscount;

    /** 保税仓关税税率 */
    @Excel(name = "保税仓关税税率")
    private String bondedTariffRate;

    /** 海外仓消费税税率 */
    @Excel(name = "海外仓消费税税率")
    private String overseasConsumptionRate;

    /** 海外仓消费税税率折扣 */
    @Excel(name = "海外仓消费税税率折扣")
    private String overseasConsumptionRateDiscount;

    /** 创建时间 */
    private Date createTime;

    public ShopRate(String bondedTariffRateDiscount, String bondedVatRate, String bondedVatRateDiscount, String bondedConsumptionRate, String bondedConsumptionRateDiscount, String domesticTariffRate, String domesticTariffRateDiscount, String domesticVatRate, String domesticVatRateDiscount, String domesticConsumptionRate, String domesticConsumptionRateDiscount, String overseasTariffRate, String overseasTariffRateDiscount, String overseasVatRate, String overseasVatRateDiscount, String bondedTariffRate, String overseasConsumptionRate, String overseasConsumptionRateDiscount) {
        this.bondedTariffRateDiscount = bondedTariffRateDiscount;
        this.bondedVatRate = bondedVatRate;
        this.bondedVatRateDiscount = bondedVatRateDiscount;
        this.bondedConsumptionRate = bondedConsumptionRate;
        this.bondedConsumptionRateDiscount = bondedConsumptionRateDiscount;
        this.domesticTariffRate = domesticTariffRate;
        this.domesticTariffRateDiscount = domesticTariffRateDiscount;
        this.domesticVatRate = domesticVatRate;
        this.domesticVatRateDiscount = domesticVatRateDiscount;
        this.domesticConsumptionRate = domesticConsumptionRate;
        this.domesticConsumptionRateDiscount = domesticConsumptionRateDiscount;
        this.overseasTariffRate = overseasTariffRate;
        this.overseasTariffRateDiscount = overseasTariffRateDiscount;
        this.overseasVatRate = overseasVatRate;
        this.overseasVatRateDiscount = overseasVatRateDiscount;
        this.bondedTariffRate = bondedTariffRate;
        this.overseasConsumptionRate = overseasConsumptionRate;
        this.overseasConsumptionRateDiscount = overseasConsumptionRateDiscount;
    }
}
