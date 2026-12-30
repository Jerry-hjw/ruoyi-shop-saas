package com.ruoyi.model.domain;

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
@TableName("shop_domestic_warehouse")
@KeySequence(value = "seq_shop_domestic_warehouse")
public class ErpShopDomesticWarehouse extends ErpShopSuperWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

}
