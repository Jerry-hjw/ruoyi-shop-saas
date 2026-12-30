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
 * 商城地域运费规则对象 shop_transport_rule_area
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_transport_rule_area")
@KeySequence(value = "seq_shop_transport_rule_area")
public class ShopTransportRuleArea implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 运费规则ID */
    @Excel(name = "运费规则ID")
    private Long transportRuleId;

    /** 区域ID */
    @Excel(name = "区域ID")
    private Long areaId;

    private Date createTime;
}
