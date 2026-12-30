package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.model.DistributorPromotionModel;
import com.ruoyi.shop.model.ShopProductChangePriceCompositeModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 改价单详情对象 shop_change_product_price_detail
 *
 * @author ruoyi
 * @date 2022-02-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_product_price_detail")
@KeySequence(value = "seq_shop_change_product_price_detail")
public class ShopChangeProductPriceDetail implements Serializable {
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
     * 仓库类型：0-保税仓；1-国内仓；2-海外仓
     */
    @Excel(name = "仓库类型")
    private Integer warehouseType;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 会员价格
     */
    @Excel(name = "会员价格")
    private BigDecimal price;

    /**
     * 初级加盟价格
     */
    @Excel(name = "初级加盟价格")
    private BigDecimal agentPrice;

    /**
     * 高级加盟价格
     */
    @Excel(name = "高级加盟价格")
    private BigDecimal secAgentPrice;

    /**
     * 区域加盟价
     */
    @Excel(name = "区域加盟价")
    private BigDecimal regionalAgentPrice;

    /**
     * 省级加盟价
     */
    @Excel(name = "省级加盟价")
    private BigDecimal provincialAgentPrice;

    /**
     * 市场价
     */
    @Excel(name = "市场价")
    private BigDecimal originalPrice;

    /**
     * 成本价（平均）
     */
    private BigDecimal unitCost;

    /**
     * 进货价（最高）
     */
    private BigDecimal inPrice;

    /**
     * 总分成利润
     */
    @Excel(name = "总部利润价")
    private BigDecimal totalProfitPrice;



    /**
     * 总分成利润
     */
    @Excel(name = "总部利润")
    private BigDecimal totalProfit;


    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private String spData;

    @TableField(exist = false)
    private String skuName;


    //库存
    @Excel(name = "库存")
    private Integer stock;

    //最新进货价
    @Excel(name = "最新进货价")
    private BigDecimal newPrice;

    //改价类型 0阶梯 1等分 2手动
    private Integer type;

    @TableField(exist = false)
    private List<ShopProductChangePriceCompositeModel> compositeModelList;

    /**高佣产品调整单号*/
    private Long distributorPromotionId;

    @TableField(exist = false)
    private DistributorPromotionModel distributorPromotion;
    @TableField(exist = false)
    private DistributorPromotionModel oldDistributorPromotion;
    //商品类型0--单品 1-- 套装 2 --复合
    private Integer productType;

    //组装数量
    private Integer combinQty;

    //组装单品商品id
    private Long relateProductId;

    //组装单品规格id
    private Long relateSkuStockId;

    /**
     * 原分销价，不保留小数位
     */
    private BigDecimal oldDpPrice;

    /**
     * 原分销有效期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date oldDpTime;
    /**
     * 总分成利润
     */
    @Excel(name = "总部利润价(前)")
    @TableField(exist = false)
    private BigDecimal totalProfitPriceBefore;

    /**
     * 总分成利润
     */
    @Excel(name = "总部利润（前）")
    @TableField(exist = false)
    private BigDecimal totalProfitBefore;



    /**
     * 商品锚定币种
     */
    private String exchangeCurrency;

    /**
     * 调价前汇率
     */
    private BigDecimal exchangeRateBefore;

    /**
     * 调价后汇率
     */
    private BigDecimal exchangeRateAfter;

    @TableField(exist = false)
    private String exchangeRateRatio;

   /* //组装单品规格id
    @TableField(exist = false)
    private BigDecimal price_before;

    //组装单品规格id
    @TableField(exist = false)
    private BigDecimal originalPriceBefore;

    //组装单品规格id
    @TableField(exist = false)
    private BigDecimal agent_price_before;

    //组装单品规格id
    @TableField(exist = false)
    private BigDecimal sec_agent_price_before;

    //组装单品规格id
    @TableField(exist = false)
    private BigDecimal regional_agent_price_before;

    //组装单品规格id
    @TableField(exist = false)
    private BigDecimal provincial_agent_price_before;*/
}
