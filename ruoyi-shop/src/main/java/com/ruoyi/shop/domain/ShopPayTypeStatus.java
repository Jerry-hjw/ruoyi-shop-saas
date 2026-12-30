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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付类型表对象 shop_pay_type_status
 *
 * @author ruoyi
 * @date 2021-06-03
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_pay_type_status")
@KeySequence(value = "seq_shop_pay_type_status")
public class ShopPayTypeStatus implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    private Date createTime;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private String type;

    /** 是否启用 */
    @Excel(name = "是否启用")
    private Boolean enabled;

    /** 支持的仓库，以逗号分割 */
    @Excel(name = "支持的仓库，以逗号分割")
    private String warehouses;

    @Excel(name = "最大限额")
    private BigDecimal maxlimit;


    /** 是否需要手续费 */
    @Excel(name = "是否需要手续费")
    private Boolean enabledCharge;

    /** 手续费百分比 */
    @Excel(name = "手续费百分比")
    private BigDecimal chargePercent;
}
