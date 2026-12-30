package com.ruoyi.shop.model;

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

/**改价单百分比
 * @author ligenlin
 * @create 2022-05:12-11:58
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("change_product_price_percentage")
@KeySequence(value = "seq_change_product_price_percentage")
public class ChangeProductPricePercentageModel implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    @Excel(name = "商品id")
    private Long productId;

    @Excel(name = "零售价百分比")
    private BigDecimal originalPricePercentage;

    @Excel(name = "会员价百分比")
    private BigDecimal pricePercentage;

    @Excel(name = "初级加盟价百分比")
    private BigDecimal agentPricePercentage;

    @Excel(name = "高级加盟价格百分比")
    private BigDecimal secAgentPricePercentage;

    @Excel(name = "区域加盟价格百分比")
    private BigDecimal regionalAgentPricePercentage;

    @Excel(name = "省级加盟价格百分比")
    private BigDecimal provincialAgentPricePercentage;

    @Excel(name = "创建时间")
    private Date createTime;


}
