package com.ruoyi.model.domain;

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

/**
 * 【内部销售单详情商品rfid】对象 erp_b2b_order_detail_rfid
 *
 * @author ruoyi
 * @date 2021-09-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_b2b_order_detail_rfid")
@KeySequence(value = "seq_erp_b2b_order_detail_rfid")
public class ErpB2bOrderDetailRfid implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 内部销售单id
     */
    @Excel(name = "内部销售单id")
    private Long b2bOrderId;

    /**
     * 内部销售单详情id
     */
    @Excel(name = "内部销售单详情id")
    private Long b2bOrderDetailId;

    /**
     * 仓库商品rfid列表id
     */
    @Excel(name = "仓库商品rfid列表id")
    private Long warehouseProductId;

    /**
     * rfid编码
     */
    @Excel(name = "rfid编码")
    private String rfid;

    @TableField(exist = false)
    private ErpWarehouseProducts warehouseProducts;
}
