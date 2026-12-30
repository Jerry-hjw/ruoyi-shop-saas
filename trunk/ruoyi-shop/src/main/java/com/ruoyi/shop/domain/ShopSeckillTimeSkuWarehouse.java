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
 * 秒杀活动仓库分配对象 shop_seckill_time_sku_warehouse
 *
 * @author ruoyi
 * @date 2021-04-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_seckill_time_sku_warehouse")
@KeySequence(value = "seq_shop_seckill_time_sku_warehouse")
public class ShopSeckillTimeSkuWarehouse implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** shop_secondkill_activity_time表的ID */
    @Excel(name = "shop_secondkill_activity_time表的ID")
    private Long seckillTimeSkuId;

    /** 仓库ID */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /** 分配的数量 */
    @Excel(name = "分配的数量")
    private Integer count;

    /** 创建时间 */
    private Date createTime;
}
