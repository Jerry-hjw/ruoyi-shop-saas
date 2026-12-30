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
 * 加盟商月结（总）对象 shop_alliance_rebate_monthly_settle_total
 *
 * @author ruoyi
 * @date 2022-01-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_alliance_rebate_monthly_settle_total")
@KeySequence(value = "seq_shop_alliance_rebate_monthly_settle_total")
public class ShopAllianceRebateMonthlySettleTotal implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 结算单编号
     */
    @Excel(name = "总结算单编号", width = 30, sort = 20)
    private String settleSn;

    /**
     * 新结算单编号（拒绝后生成新的单）
     */
    private String newSettleSn;

    /**
     * 总结算金额
     */
    @Excel(name = "总结算金额", sort = 60)
    private BigDecimal settleAmountTotal;

    /**
     * 总金额
     */
    @Excel(name = "总金额", sort = 50)
    private BigDecimal amountTotal;

    /**
     * 状态
     */
    @Excel(name = "状态", readConverterExp = "0=待审批,1=已完成,2=已拒绝", sort = 10)
    private Integer status;

    /**
     * $column.columnComment
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTimeBegin;

    /**
     * $column.columnComment
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTimeEnd;

    /**
     * 结算月份：202110
     */
    private Integer settleMonth;

    /**
     * 审核人（sys_user）
     */
    private Long checkerId;

    /**
     * 审批时间
     */
    @Excel(name = "审批时间", width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 70)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkTime;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 40)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
