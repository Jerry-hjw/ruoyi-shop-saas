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
 * 【请填写功能名称】对象 shop_take_delivery_area_pos
 * 
 * @author ruoyi
 * @date 2021-06-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_area_pos")
@KeySequence(value = "seq_shop_take_delivery_area_pos")
public class ShopTakeDeliveryAreaPos implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 提货点id */
    @Excel(name = "提货点id")
    private Long takePointId;

    /** pos机id */
    @Excel(name = "pos机id")
    private Long posId;
}
