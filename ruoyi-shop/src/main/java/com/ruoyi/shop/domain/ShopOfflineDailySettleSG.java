package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 线下销售及到店付款日结对象 shop_offline_daily_settle
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_offline_daily_settle")
@KeySequence(value = "seq_shop_offline_daily_settle")
public class ShopOfflineDailySettleSG implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 日结单号
     */
    @Excel(name = "日结单号", sort = 0, width = 30)
    private String settleSn;

    /**
     * 交易总金额（HKD）
     */
    @Excel(name = "交易总金额（SGD）", sort = 30)
    private BigDecimal tradeAmountTotalHkd;

    /**
     * 日结实收金额（SGD）
     */

    // TODO: 2022/3/31  海外版需要打开 Excel
    @Excel(name = "交易总金额（SGD）", sort = 30)
    private BigDecimal dailyActualSettleAmountHkd;

    /**
     * 日结实收金额（MOP）
     */
    @Excel(name = "日结实收金额（SGD）", sort = 50)
    private BigDecimal dailyActualSettleAmountMop;

    /**
     * 月结应收（SGD）
     */
    @Excel(name = "月结应收（SGD）", sort = 60)
    private BigDecimal monthlyActualSettleAmountHkd;

    /**
     * 状态：0-待审批；1-待收款；2-已完成；
     */
    private Integer status;

    /**
     * 日结时间
     */
    @Excel(name = "日结时间", dateFormat = "yyyy-MM-dd", sort = 10)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 销售地点
     */
    @Excel(name = "销售地点", sort = 20)
    private String saleLocation;

    /**
     * 所有支付方式，json格式
     */
    private String allPayType;

    private String voucherPic;

}
