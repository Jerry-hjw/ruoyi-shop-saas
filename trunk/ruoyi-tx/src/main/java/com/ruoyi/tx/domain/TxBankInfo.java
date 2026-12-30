package com.ruoyi.tx.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 银行信息对象 tx_bank_info
 *
 * @author ruoyi
 * @date 2021-07-07
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tx_bank_info")
@KeySequence(value = "seq_tx_bank_info")
public class TxBankInfo implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 银行代码 */
    @Excel(name = "银行代码")
    private String code;

    /** 银行名称（英文） */
    @Excel(name = "银行名称" , readConverterExp = "英=文")
    private String nameEn;

    /** 银行名称（中文） */
    @Excel(name = "银行名称" , readConverterExp = "中=文")
    private String name;

    /** 创建时间 */
    private Date createTime;

    private Integer sort;

    /** 银行卡类型 */
    private String bankType;
}
