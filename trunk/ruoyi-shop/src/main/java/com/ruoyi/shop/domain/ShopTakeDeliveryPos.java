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
 * 【请填写功能名称】对象 shop_take_delivery_pos
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_pos")
@KeySequence(value = "seq_shop_take_delivery_pos")
public class ShopTakeDeliveryPos implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** POS机终端号 */
    @Excel(name = "POS机终端号")
    private String terminalNumber;

    /** POS机密码 */
    @Excel(name = "POS机密码")
    private String password;

    /** 创建时间 */
    private Date createTime;

    /** POS机启用状态（0：正常；1：禁用） */
    @Excel(name = "POS机启用状态" , readConverterExp = "0=正常；1=禁用")
    private Integer status;

    @Excel(name = "提货点id")
    private Long takePointId;

    /** 是否支持销售功能（（1：是；0：否）） */
    @Excel(name = "是否支持销售功能" , readConverterExp = "0=否；1=是")
    private Integer isSupportSalesFunction;

    /** 仓库ID */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /** 是否支持盘点功能（1：是；0：否） */
    @Excel(name = "是否支持盘点功能" , readConverterExp = "0=否；1=是")
    private Integer isSupportInventory;

    /**
     * 日结时间
     */
    private Date dailySettlementTime;

    /**
     * 现金日结时间
     */
    private Date dailySettlementCashTime;

    /**
     * 1.仓库 2.销售点
     */
    private Integer posType;


    /**
     * 销售点id
     */
    private Long salespointId;
}
