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
 * 秒杀活动产品对象 shop_seckill_activity_time_product
 *
 * @author ruoyi
 * @date 2021-03-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_activity_product")
@KeySequence(value = "seq_shop_activity_product")
public class ShopActivityProduct implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 产品ID */
    @Excel(name = "产品ID")
    private Long productId;

    /** 限时购ID */
    @Excel(name = "精选活动ID")
    private Long activityId;

    /** 默认价格ID  */
    @Excel(name = "默认价格ID ")
    private Long showPriceSkuId;

    private Integer sort;

    /** 创建时间 */
    private Date createTime;

    private Integer warehouseType;

    @TableField(exist = false)
    private String name;

    /** 上架状态(0:下架； 1：上架) */
    private Integer shelfStatus;

}
