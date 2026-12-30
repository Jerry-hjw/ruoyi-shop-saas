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
 * 秒杀活动关联rfid表对象 shop_seckill_sku_warehouse_products
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_seckill_sku_warehouse_products")
@KeySequence(value = "seq_shop_seckill_sku_warehouse_products")
public class ShopSeckillSkuWarehouseProducts implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 秒杀商品表 */
    @Excel(name = "秒杀商品表")
    private Long seckillTimeProductId;

    /** rfid商品表 */
    @Excel(name = "rfid商品表")
    private Long warehouseProductsId;

    /** 秒杀规格商品表 */
    @Excel(name = "秒杀规格商品表")
    private Long seckillActivityTimeSkuId;

    /**0--待销售 1--待支付 2 -- 已支付  3 -- 已下架 */
    private Integer status;

}
