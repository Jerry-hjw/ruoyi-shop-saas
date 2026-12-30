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
 * 交易标管理对象 tx_trade_subject
 *
 * @author ruoyi
 * @date 2020-12-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tx_trade_subject")
@KeySequence(value = "seq_tx_trade")
public class TxTradeSubject implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 交易标的名称 */
    @Excel(name = "交易标的名称")
    private String name;

    /** 交易标的描述 */
    @Excel(name = "交易标的描述")
    private String description;

    /** 所属贸易类型：0、服务贸易 1、货物贸易 */
    @Excel(name = "所属贸易类型：0、服务贸易 1、货物贸易")
    private Long commerceType;

    /** 交易标的代码 */
    @Excel(name = "交易标的代码")
    private String code;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
