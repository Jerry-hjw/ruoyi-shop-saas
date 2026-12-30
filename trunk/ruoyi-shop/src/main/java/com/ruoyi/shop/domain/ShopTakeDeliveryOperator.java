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
 * 【请填写功能名称】对象 shop_take_delivery_operator
 * 
 * @author ruoyi
 * @date 2021-05-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_operator")
@KeySequence(value = "seq_shop_take_delivery_operator")
public class ShopTakeDeliveryOperator implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 操作员编号 */
    @Excel(name = "操作员编号")
    private String operatorSn;

    /** 操作员名称 */
    @Excel(name = "操作员名称")
    private String operatorName;

    /** 创建时间 */
    private Date createTime;

    /** 账号 */
    @Excel(name = "账号")
    private String account;

    /** 密码 */
    @Excel(name = "密码")
    private String password;

    /** 账号状态（0：正常； 1：停用） */
    @Excel(name = "账号状态" , readConverterExp = "1=正常；,0=停用")
    private Integer status;

    /** 修改时间 */
    private Date updateTime;
}
