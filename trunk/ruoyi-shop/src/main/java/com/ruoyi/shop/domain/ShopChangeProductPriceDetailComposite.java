package com.ruoyi.shop.domain;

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
import java.math.BigDecimal;

/**
 * 改价单详情（复合商品）对象 shop_change_product_price_detail_composite
 *
 * @author ruoyi
 * @date 2022-02-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_product_price_detail_composite")
@KeySequence(value = "seq_shop_change_product_price_detail_composite")
public class ShopChangeProductPriceDetailComposite implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 改价单id
     */
    @Excel(name = "改价单id")
    private Long changeProductPriceId;

    /**
     * 改价单详情id
     */
    @Excel(name = "改价单详情id")
    private Long changeProductPriceDetailId;

    /**
     * 复合商品id
     */
    @Excel(name = "复合商品id")
    private Long compositeProductId;

    /**
     * 组成复合商品的商品数
     */
    @Excel(name = "组成复合商品的商品数")
    private Integer productNum;

    private BigDecimal unitCost;

    private BigDecimal inPrice;

    @TableField(exist = false)
    private String productName;

    //库存
    private Integer stock;

    //改价类型 0阶梯 1手动 2 等分
    private Integer type;


    /**
     * 会员价格
     */
    private BigDecimal price;

    /**
     * 初级加盟价格
     */
    private BigDecimal agentPrice;

    /**
     * 高级加盟价格
     */
    private BigDecimal secAgentPrice;

    /**
     * 区域加盟价
     */
    private BigDecimal regionalAgentPrice;

    /**
     * 省级加盟价
     */
    private BigDecimal provincialAgentPrice;

    /**
     * 市场价
     */
    private BigDecimal originalPrice;



    /**
     * 市场价（前）
     */
    private BigDecimal originalPriceBefore;

    /**
     * 会员价格（前）
     */
    private BigDecimal priceBefore;

    /**
     * 初级加盟价格（前）
     */
    private BigDecimal agentPriceBefore;

    /**
     * 高级加盟价格（前）
     */
    private BigDecimal secAgentPriceBefore;

    /**
     * 区域加盟价（前）
     */
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 省级加盟价（前）
     */
    private BigDecimal provincialAgentPriceBefore;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfitPrice;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfitPriceBefore;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfit;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfitBefore;


    //最新进货价
    private BigDecimal newPrice;

    /**高佣产品调整单号*/
    private Long distributorPromotionId;

}
