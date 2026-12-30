package com.ruoyi.model.domain;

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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 账户管理对象 erp_account
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_account")
@KeySequence(value = "seq_erp_account")
public class ErpAccount implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 账号名称
     */
    @Excel(name = "账号名称")
    private String name;

    /**
     * 账号编号
     */
    @Excel(name = "账号编号")
    private String accountNo;

    /**
     * 账号类型（0=&gt;系统账号，1=&gt;分销商账号）
     */
    @Excel(name = "账号类型", readConverterExp = "0=系统账号,1=分销商账号")
    private Integer type;

    /**
     * 可用余额
     */
    @Excel(name = "可用余额")
    private BigDecimal availableBalance;

    /**
     * 冻结金额
     */
    @Excel(name = "冻结金额")
    private BigDecimal frozenBalance;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 分销商ID
     */
    private Long distributorId;

    /**
     * 加盟商ID
     */
    private Long franchiseeId;

    private Long memberId;

}
