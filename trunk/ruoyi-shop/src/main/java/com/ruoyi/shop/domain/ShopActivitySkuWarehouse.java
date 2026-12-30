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
 * 精品活动仓库对象 shop_activity_sku_warehouse
 *
 * @author ruoyi
 * @date 2021-04-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_activity_sku_warehouse")
@KeySequence(value = "seq_shop_activity_sku_warehouse")
public class ShopActivitySkuWarehouse implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** shop_activity_sku表的ID */
    @Excel(name = "shop_activity_sku表的ID")
    private Long activitySkuId;

    /** 仓库ID */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /** 分配的数量 */
    @Excel(name = "分配的数量")
    private Integer count;

    /** 创建时间 */
    private Date createTime;
}
