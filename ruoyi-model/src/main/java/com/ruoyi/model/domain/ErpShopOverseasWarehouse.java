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
@TableName("shop_overseas_warehouse")
@KeySequence(value = "seq_shop_overseas_warehouse")
public class ErpShopOverseasWarehouse extends ErpShopSuperWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

}
