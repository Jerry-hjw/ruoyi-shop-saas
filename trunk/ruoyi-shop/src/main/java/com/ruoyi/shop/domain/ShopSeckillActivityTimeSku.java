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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 秒杀活动产品系列对象 shop_seckill_activity_time_sku
 *
 * @author ruoyi
 * @date 2021-03-11
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_seckill_activity_time_sku")
@KeySequence(value = "seq_shop_seckill_activity_time_sku")
public class ShopSeckillActivityTimeSku implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 限时购产品ID */
    @Excel(name = "限时购产品ID")
    private Long seckillTimeProductId;

    /** 货物ID */
    @Excel(name = "货物ID")
    private Long skuStockId;

    /** 秒杀商品分配总库存 */
    @Excel(name = "秒杀商品分配总库存")
    private Integer count;

    /** 	秒杀商品现有库存 */
    @Excel(name = "	秒杀商品现有库存")
    private Integer surplusStock;

    /** 每人限购数量 */
    @Excel(name = "每人限购数量")
    private Integer limitCount;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sort;

    /** 创建时间 */
    private Date createTime;

    /** 活动价格 */
    private BigDecimal price;

    @TableField(exist = false)
    private BigDecimal priceOld;
}
