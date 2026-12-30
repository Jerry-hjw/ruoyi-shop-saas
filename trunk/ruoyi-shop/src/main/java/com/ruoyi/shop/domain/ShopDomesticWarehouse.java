package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 商品国内仓管理对象 shop_domestic_warehouse
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_domestic_warehouse")
@KeySequence(value = "seq_shop_domestic_warehouse")
public class ShopDomesticWarehouse extends ShopSuperWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

}
