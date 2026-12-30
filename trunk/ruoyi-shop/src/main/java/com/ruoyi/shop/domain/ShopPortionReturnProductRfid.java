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
 * 退货商品对象 shop_portion_return_product_rfid
 *
 * @author ruoyi
 * @date 2021-09-23
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_portion_return_product_rfid")
@KeySequence(value = "seq_shop_portion_return_product_rfid")
public class ShopPortionReturnProductRfid implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 退货商品表id
     */
    @Excel(name = "退货商品表id")
    private Long portionReturnProductId;

    /**
     * RFID
     */
    @Excel(name = "RFID")
    private String rfid;

}
