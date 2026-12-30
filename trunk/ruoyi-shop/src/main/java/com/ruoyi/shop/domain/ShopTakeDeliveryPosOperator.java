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
 * 【请填写功能名称】对象 shop_take_delivery_pos_operator
 * 
 * @author ruoyi
 * @date 2021-05-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_pos_operator")
@KeySequence(value = "seq_shop_take_delivery_pos_operator")
public class ShopTakeDeliveryPosOperator implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** POS机id */
    @Excel(name = "POS机id")
    private Long posId;

    /** 操作员id */
    @Excel(name = "操作员id")
    private Long operatorId;
}
