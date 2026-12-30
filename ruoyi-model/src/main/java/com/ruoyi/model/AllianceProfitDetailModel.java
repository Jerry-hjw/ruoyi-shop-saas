package com.ruoyi.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class AllianceProfitDetailModel implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 清算单编号
     */
    @Excel(name = "结算单编号", sort = 1, width = 30)
    private String settleSn;

    /**
     * 加盟商ID
     */
    private Long franchiseeId;

    /**
     * 总清算金额
     */
    @Excel(name = "结算金额", sort = 60)
    private BigDecimal settleAmountTotal;

    @Excel(name = "总金额", sort = 30)
    private BigDecimal amountTotal;

    /**
     * 状态：0-&gt;待审批；1-&gt;已完成；2-&gt;已拒绝；
     */
    @Excel(name = "状态", sort = 70, readConverterExp = "0=待审批,1=已完成,2=已拒绝")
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
     * 清算月份：202110
     */
    private Integer settleMonth;

    /**
     * 单月销售金额【从】
     */
    private BigDecimal saleAmountFrom;

    /**
     * 单月销售金额【到】
     */
    private BigDecimal saleAmountTo;

    /**
     * 分润比例【基本】
     */
    private BigDecimal baseProfitPercent;

    /**
     * 分润比例【超额】
     */
    private BigDecimal superProfitPercent;

    /**
     * 新清算单编号（拒绝后生成新的单）
     */
    private String newSettleSn;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
