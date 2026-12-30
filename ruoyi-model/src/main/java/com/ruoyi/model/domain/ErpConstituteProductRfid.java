package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 组装商品与被组装的单品商品关系列 erp_constitute_product_rfid
 *
 * @author zhengyu
 * @date 2021-09-18
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_constitute_product_rfid")
@KeySequence(value = "seq_erp_constitute_product_rfid")
public class ErpConstituteProductRfid implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /**
     * 1- 组装单，2-拆装单
     */
    private Integer type;

    /**
     * 套装商品RFID记录ID
     */
    private Long setWarehouseProductId;

    /**
     * 单品商品RFID记录ID
     */
    private Long warehouseProductId;

    /**
     * 组装单或拆装单编号
     */
    private Long constituteId;

    private Long constituteDetailId;

}
