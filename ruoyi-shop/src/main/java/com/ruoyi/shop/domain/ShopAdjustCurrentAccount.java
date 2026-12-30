package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 流水调整对象 shop_adjust_current_account
 * 
 * @author ruoyi
 * @date 2022-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_adjust_current_account")
@KeySequence(value = "seq_shop_adjust_current_account")
public class ShopAdjustCurrentAccount implements Serializable {

private static final long serialVersionUID=1L;

    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 原始单编号 */
    @Excel(name = "原始单编号")
    private String originalNo;

    /** 调整原因 */
    @Excel(name = "调整原因")
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 操作人ID */
    @Excel(name = "操作人ID")
    private Long operationId;

    /** 操作人*/
    @TableField(exist = false)
    private String operationName;
}
