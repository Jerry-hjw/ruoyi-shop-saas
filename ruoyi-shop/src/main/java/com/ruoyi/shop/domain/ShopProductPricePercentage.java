package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author ligenlin
 * @create 2022-05:18-16:45
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_price_percentage")
@KeySequence(value = "seq_shop_product_price_percentage")
public class ShopProductPricePercentage implements Serializable {

    @TableId("id")
    private Long id;

    //五等分零售价百分比
    private BigDecimal otherOriginalPricePercentage;

    //零售价百分比
    private BigDecimal originalPricePercentage;

    //会员价百分比
    private BigDecimal pricePercentage;

    //初级加盟价百分比
    private BigDecimal agentPricePercentage;

    //高级加盟价百分比
    private BigDecimal secAgentPricePercentage;
    //区域加盟价百分比
    private BigDecimal regionalAgentPricePercentage;
    //省级加盟价百分比
    private BigDecimal provincialAgentPricePercentage;

    //创建时间
    private Date createTime;

    //汇率最低浮动比例
    private BigDecimal exchangeFloatingRatio;
    //汇率最高浮动比例
    private BigDecimal exchangeMaxFloatingRatio;

    //最低利润
    private BigDecimal exchangeMinProfit;
}
