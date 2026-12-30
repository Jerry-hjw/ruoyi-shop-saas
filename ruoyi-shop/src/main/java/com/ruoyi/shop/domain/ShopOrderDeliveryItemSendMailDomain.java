package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_delivery_item")
@KeySequence(value = "seq_shop_order_delivery_item")
public class ShopOrderDeliveryItemSendMailDomain implements Serializable {

    private Long productId;

    private Long productSkuId;

    private String productName;

    /** 购买数量 */

    private Long productQuantity;

    private String unionName;

    private Integer toOutQty;

    private Integer outQty;
}
