package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * 调价单历史对象 shop_change_product_price_history
 *
 * @author ruoyi
 * @date 2022-02-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_product_price_history")
@KeySequence(value = "seq_shop_change_product_price_history")
public class ShopChangeProductPriceHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库类型：0保税仓；1国内仓；2海外仓
     */
    private Integer warehouseType;
    /**
     * 改价单ID
     */
    @Excel(name = "调价单")
    @TableField(value = "")
    private Long scppId;

    /**
     * 仓库类型
     */
    @Excel(name = "仓库类型")
    @TableField(value = "", exist = false)
    private String setWarehouseTypeName;

    /**
     * 商品id
     */
    @Excel(name = "商品编号")
    private Long productId;

    /**
     * 商品名称
     */
    @Excel(name = "商品货号")
    @TableField(value = "", exist = false)
    private String productSn;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @TableField(value = "", exist = false)
    private String productName;

    /**
     * 规格
     */
    @Excel(name = "规格")
    @TableField(value = "", exist = false)
    private String productSkuName;

    /**
     * 市场价（前）
     */
    @Excel(name = "零售价（前）")
    private BigDecimal originalPriceBefore;

    /**
     * 市场价（后）
     */
    @Excel(name = "零售价（后）")
    private BigDecimal originalPriceAfter;

    /**
     * 会员价（前）
     */
    @Excel(name = "会员价（前）")
    private BigDecimal priceBefore;

    /**
     * 会员价（后）
     */
    @Excel(name = "会员价（后）")
    private BigDecimal priceAfter;

    /**
     * 初级加盟价（前）
     */
    @Excel(name = "初级加盟价（前）")
    private BigDecimal agentPriceBefore;

    /**
     * 初级加盟价（后）
     */
    @Excel(name = "初级加盟价（后）")
    private BigDecimal agentPriceAfter;

    /**
     * 高级加盟价（前）
     */
    @Excel(name = "高级加盟价（前）")
    private BigDecimal secAgentPriceBefore;

    /**
     * 高级加盟价（后）
     */
    @Excel(name = "高级加盟价（后）")
    private BigDecimal secAgentPriceAfter;

    /**
     * 区域加盟价（前）
     */
    @Excel(name = "区域加盟价（前）")
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 区域加盟价（后）
     */
    @Excel(name = "区域加盟价（后）")
    private BigDecimal regionalAgentPriceAfter;

    /**
     * 省级加盟价（前）
     */
    @Excel(name = "省级加盟价（前）")
    private BigDecimal provincialAgentPriceBefore;

    /**
     * 省级加盟价（后）
     */
    @Excel(name = "省级加盟价（后）")
    private BigDecimal provincialAgentPriceAfter;

    @Excel(name = "总部利润价（前）")
    private BigDecimal totalProfitPriceBefore;

    @Excel(name = "总部利润价（后）")
    private BigDecimal totalProfitPriceAfter;

    @Excel(name = "总部利润（前）")
    private BigDecimal totalProfit;

    @Excel(name = "总部利润（后）")
    private BigDecimal totalProfitBefore;
    /**
     * 商品锚定币种
     */
    @Excel(name = "锚定币种")
    private String exchangeCurrency;
    /**
     * 调价前汇率
     */
    @Excel(name = "调价汇率（前）")
    private BigDecimal exchangeRateBefore;

    /**
     * 调价后汇率
     */
    @Excel(name = "调价汇率（后）")
    private BigDecimal exchangeRateAfter;

    /**
     * 汇率浮动比例
     */
    @Excel(name = "汇率浮动比例")
    @TableField(exist = false)
    private String exchangeRateRatio;

    /**
     * 操作人（sys_user）
     */
    @Excel(name = "操作人")
    @TableField(value = "", exist = false)
    private String creatorName;

    /**
     * 审核人（sys_user）
     */
    @Excel(name = "审核人")
    @TableField(value = "", exist = false)
    private String approverName;

    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * $column.columnComment
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "", exist = false)
    private Date settleTimeBegin;

    /**
     * $column.columnComment
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "", exist = false)
    private Date settleTimeEnd;

    private Long skuStockId;

    private Long creator;

    private Long approver;

    /**
     * 调价单类型(0:普通调价单；1：自动调价单)
     */
    private Integer type;

    public void setWarehouseTypeName(String name) {
        this.setWarehouseTypeName = name;
    }

}
