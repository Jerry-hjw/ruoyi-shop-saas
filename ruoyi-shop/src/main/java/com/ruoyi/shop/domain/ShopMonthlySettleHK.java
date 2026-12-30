package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.model.ShopMonthlySettlePayTypeModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商城月结对象 shop_monthly_settle
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_monthly_settle")
@KeySequence(value = "seq_shop_monthly_settle")
public class ShopMonthlySettleHK implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 月结单号
     */
    @Excel(name = "月结单号", width = 30)
    private String settleSn;

    /**
     * 线上交易总金额（HKD）
     */
    @Excel(name = "线上交易总金额（HKD）", width = 20)
    private BigDecimal onlineTradeAmountTotal;

    /**
     * 线上退款总金额（HKD）
     */
    @Excel(name = "线上退款总金额（HKD）", width = 20)
    private BigDecimal onlineRefundAmountTotal;

    /**
     * 线下交易总金额（HKD）
     */
    @Excel(name = "线下交易总金额（HKD）", width = 20)
    private BigDecimal offlineTradeAmountTotal;

    /**
     * 线下月结实收金额（HKD）
     */
    @Excel(name = "线下月结实收金额（HKD）", width = 20)
    private BigDecimal offlineMonthlyActualAmount;

    /**
     * 线下月结应收金额（HKD）
     */
    @Excel(name = "线下月结应收金额（HKD）", width = 20)
    private BigDecimal offlineMonthlyReceiveAmount;

    /**
     * 所有支付方式，json格式
     */
    private String allPayType;

    /**
     * 状态：0待审批；1已审批；
     */
    @Excel(name = "状态", readConverterExp = "0=待审批,1=已审批", width = 20)
    private Integer status;

    /**
     * 月结时间
     */
//    @Excel(name = "月结时间", dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;

    /**
     * 月结时间
     */
//    @Excel(name = "月结开始时间", dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleBeginTime;

    /**
     * 月结时间
     */
//    @Excel(name = "月结结束时间", dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleEndTime;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private List<ShopMonthlySettlePayTypeModel> monthlySettlePayTypeModelList;

    @Excel(name = "月结时间")
    @TableField(exist = false)
    private String settleTimeStr;

}
