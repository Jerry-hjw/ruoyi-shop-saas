package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.model.ShopDailySettlePayTypeModel;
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
 * 商城日结对象 shop_daily_settle
 *
 * @author haojun.wu
 * @date 2022-01-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_daily_settle")
@KeySequence(value = "seq_shop_daily_settle")
public class ShopDailySettleSG implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 日结单号
     */
    @Excel(name = "日结单号", width = 30)
    private String settleSn;

    /**
     * 线上交易总金额（SGD）
     */
    @Excel(name = "线上交易总金额（SGD）", width = 20)
    private BigDecimal onlineTradeAmountTotal;

    /**
     * 线上退款总金额（SGD）
     */
    @Excel(name = "线上退款总金额（SGD）", width = 20)
    private BigDecimal onlineRefundAmountTotal;

    /**
     * 线下交易总金额（SGD）
     */
    @Excel(name = "线下交易总金额（SGD）", width = 20)
    private BigDecimal offlineTradeAmountTotal;

    /**
     * 线下日结实收金额（SGD）
     */
    @Excel(name = "线下日结实收金额（SGD）", width = 20)
    private BigDecimal offlineDailyActualAmount;

    /**
     * 线下月结应收金额（SGD）
     */
    @Excel(name = "线下月结应收金额（SGD）", width = 20)
    private BigDecimal offlineMonthlyReceiveAmount;

    /**
     * 所有支付方式，json格式
     */
    private String allPayType;

    /**
     * 状态：0=待审批,1=已审批
     */
    @Excel(name = "状态", readConverterExp = "0=待审批,1=已审批", width = 20)
    private Integer status;

    /**
     * 日结时间
     */
    @Excel(name = "日结时间", dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date settleTime;

    /**
     * 创建时间
     */
    private Date createTime;

    @TableField(exist = false)
    private List<ShopDailySettlePayTypeModel> dailySettlePayTypeModelList;

}
