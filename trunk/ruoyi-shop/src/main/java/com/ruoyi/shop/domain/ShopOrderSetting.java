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

/**
 * 订单设置对象 shop_order_setting
 * 
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("sys_config")
@KeySequence(value = "seq_sys_config")
public class ShopOrderSetting implements Serializable {

private static final long serialVersionUID=1L;

    @TableId(value = "id")
    private Long id;

    /**
     * 参数名称
     */
    @Excel(name = "参数名称")
    private String configName;

    /**
     * 参数键名
     */
    @Excel(name = "参数键名")
    private String configKey;

    /**
     * 参数键值
     */
    @Excel(name = "参数键值")
    private String configValue;

    /**
     * 系统内置（Y是 N否）
     */
    @Excel(name = "系统内置", readConverterExp = "Y=是,N=否")
    private String configType;

    /**
     * 系统参数类型
     *
     * @return
     */
    private Long sysConfigTypeId;

    /** $column.columnComment */


//    /** 秒杀订单超时关闭时间(分) */
//    @Excel(name = "秒杀订单超时关闭时间(分)")
//    private Long seckill;
//
//    /** 正常订单超时时间(分) */
//    @Excel(name = "正常订单超时时间(分)")
//    private Long normal;
//
//    /** 发货后自动确认收货时间（天） */
//    @Excel(name = "发货后自动确认收货时间" , readConverterExp = "天=")
//    private Long delivery;
//
//    /** 自动完成交易时间，不能申请售后（天） */
//    @Excel(name = "自动完成交易时间，不能申请售后" , readConverterExp = "天=")
//    private Long finishOvertime;
//
//    /** 订单完成后自动好评时间（天） */
//    @Excel(name = "订单完成后自动好评时间" , readConverterExp = "天=")
//    private Long commentOvertime;
}
